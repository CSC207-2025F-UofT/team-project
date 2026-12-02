package org.accessgraph.data_access;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.accessgraph.entity.StreetRoute;
import org.accessgraph.use_case.street_route.TravelMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.*;

class OsrmStreetRouteGatewayTest {
    private static final double[][] COURSE = {{43.6661, -79.4113}, {43.66695, -79.40221}, {43.670912, -79.385701}};
    private HttpServer server;
    private final ConcurrentLinkedQueue<String> requests = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<String> userAgents = new ConcurrentLinkedQueue<>();
    private volatile int status = 200;
    private volatile String body;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::serve);
        server.start();
        // The shape of a real answer: the whole route, then the same figures again for its one leg.
        body = "{\"code\":\"Ok\",\"routes\":[{\"geometry\":\"" + pack(COURSE).replace("\\", "\\\\")
                + "\",\"legs\":[{\"steps\":[],\"summary\":\"\",\"weight\":189.7,\"duration\":1820.8,\"distance\":2275.7}],"
                + "\"weight_name\":\"routability\",\"weight\":189.7,\"duration\":1820.8,\"distance\":2275.7}],"
                + "\"waypoints\":[{\"name\":\"Bathurst Street\",\"location\":[-79.4113,43.6661],\"distance\":3.2}]}";
    }

    @AfterEach
    void tearDown() { server.stop(0); }

    private OsrmStreetRouteGateway gateway(long millisBetweenRequests) {
        return new OsrmStreetRouteGateway(HttpClient.newHttpClient(),
                URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/"), millisBetweenRequests);
    }

    @Test
    void asksForAWalkOrADriveAndReadsTheAnswer() throws Exception {
        OsrmStreetRouteGateway gateway = gateway(0);

        StreetRoute walk = gateway.route(TravelMode.WALK, 43.6661, -79.4113, 43.6709, -79.3857);
        gateway.route(TravelMode.DRIVE, 43.6661, -79.4113, 43.6709, -79.3857);

        // The service wants longitude before latitude, and has an address of its own for each way of travelling.
        assertEquals(List.of(
                "/routed-foot/route/v1/foot/-79.411300,43.666100;-79.385700,43.670900"
                        + "?overview=full&geometries=polyline6&steps=false&alternatives=false",
                "/routed-car/route/v1/driving/-79.411300,43.666100;-79.385700,43.670900"
                        + "?overview=full&geometries=polyline6&steps=false&alternatives=false"), List.copyOf(requests));
        assertTrue(userAgents.stream().allMatch(agent -> agent.startsWith("AccessGraph/")));
        assertEquals(2275.7, walk.getMetres());
        assertEquals(1820.8, walk.getSeconds());
        assertEquals(3, walk.getLatitudes().size());
        for (int point = 0; point < COURSE.length; point++) {
            assertEquals(COURSE[point][0], walk.getLatitudes().get(point), 1e-9);
            assertEquals(COURSE[point][1], walk.getLongitudes().get(point), 1e-9);
        }
    }

    @Test
    void leavesTimeBetweenRequestsAsTheServiceAsks() throws Exception {
        OsrmStreetRouteGateway gateway = gateway(250);
        long begun = System.nanoTime();
        gateway.route(TravelMode.WALK, 43.6661, -79.4113, 43.6709, -79.3857);
        gateway.route(TravelMode.WALK, 43.6661, -79.4113, 43.6709, -79.3857);

        assertTrue((System.nanoTime() - begun) / 1_000_000 >= 240, "the second request waited its turn");
    }

    @Test
    void saysWhenThereIsNoRouteAndWhenTheServiceIsInTrouble() {
        status = 400;
        body = "{\"code\":\"NoRoute\",\"message\":\"Impossible route between points\"}";
        assertEquals("There is no street route between those stations.", assertThrows(IOException.class,
                () -> gateway(0).route(TravelMode.WALK, 43.6, -79.4, 43.7, -79.3)).getMessage());

        status = 503;
        body = "Service Unavailable";
        assertTrue(assertThrows(IOException.class, () -> gateway(0).route(TravelMode.DRIVE, 43.6, -79.4, 43.7, -79.3))
                .getMessage().contains("HTTP 503"));

        status = 200;
        body = "{\"code\":\"Ok\",\"routes\":[]}";
        assertTrue(assertThrows(IOException.class, () -> gateway(0).route(TravelMode.DRIVE, 43.6, -79.4, 43.7, -79.3))
                .getMessage().contains("could not be read"));

        // A course of a single point is no route at all.
        body = "{\"code\":\"Ok\",\"routes\":[{\"geometry\":\"" + pack(new double[][]{{43.6, -79.4}}).replace("\\", "\\\\")
                + "\",\"duration\":0,\"distance\":0}]}";
        assertTrue(assertThrows(IOException.class, () -> gateway(0).route(TravelMode.DRIVE, 43.6, -79.4, 43.7, -79.3))
                .getMessage().contains("could not be read"));
    }

    @Test
    void saysWhenTheServiceCannotBeReached() {
        server.stop(0);

        assertTrue(assertThrows(IOException.class, () -> gateway(0).route(TravelMode.WALK, 43.6, -79.4, 43.7, -79.3))
                .getMessage().contains("could not be reached"));
    }

    @Test
    void unpacksACourse() {
        List<Double> latitudes = new ArrayList<>();
        List<Double> longitudes = new ArrayList<>();

        OsrmStreetRouteGateway.decode(pack(new double[][]{{38.5, -120.2}, {40.7, -120.95}, {43.252, -126.453}}),
                latitudes, longitudes);

        assertEquals(List.of(38.5, 40.7, 43.252), latitudes);
        assertEquals(List.of(-120.2, -120.95, -126.453), longitudes);
    }

    /** Packs a course the way the service does: steps in millionths of a degree, five bits to a character. */
    private static String pack(double[][] course) {
        StringBuilder packed = new StringBuilder();
        long[] before = new long[2];
        for (double[] point : course) {
            for (int axis = 0; axis < 2; axis++) {
                long value = Math.round(point[axis] * 1e6);
                long step = value - before[axis];
                before[axis] = value;
                long bits = step < 0 ? ~(step << 1) : step << 1;
                while (bits >= 0x20) {
                    packed.append((char) ((0x20 | (bits & 0x1F)) + 63));
                    bits >>= 5;
                }
                packed.append((char) (bits + 63));
            }
        }
        return packed.toString();
    }

    private void serve(HttpExchange response) throws IOException {
        try {
            requests.add(response.getRequestURI().toString());
            userAgents.add(String.valueOf(response.getRequestHeaders().getFirst("User-Agent")));
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            response.getResponseHeaders().add("Content-Type", "application/json");
            response.sendResponseHeaders(status, bytes.length);
            response.getResponseBody().write(bytes);
        } finally {
            response.close();
        }
    }
}
