package org.accessgraph.data_access;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.accessgraph.interface_adapter.VectorTile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class OpenFreeMapGatewayTest {
    @TempDir Path cacheDirectory;
    private HttpServer server;
    private final ConcurrentLinkedQueue<String> requests = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<String> accepted = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<String> conditionalRequests = new ConcurrentLinkedQueue<>();
    private volatile String index;
    private volatile boolean expireTiles;
    private volatile boolean uncompressed;
    private volatile boolean outage;
    private volatile int tileStatus = 200;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/planet", this::serveIndex);
        server.createContext("/data/", this::serveTile);
        server.start();
        // The index names the address of the current data set, as the real service does.
        index = "{\"tilejson\":\"3.0.0\",\"maxzoom\":14,\"tiles\":[\"" + endpoint() + "/data/week-48/{z}/{x}/{y}.pbf\"]}";
    }

    @AfterEach
    void tearDown() { server.stop(0); }

    @Test
    void findsTheDataSetThenDownloadsUnpacksAndKeepsTiles() throws Exception {
        VectorTile tile = gateway().tile(14, 4578, 5979);

        assertEquals("Toronto", tile.layer("place").features.get(0).text("name"));
        assertEquals(List.of("/planet", "/data/week-48/14/4578/5979.pbf"), List.copyOf(requests));
        assertEquals(List.of("gzip"), List.copyOf(accepted));

        requests.clear();
        assertEquals("primary", gateway().tile(14, 4578, 5979).layer("transportation").features.get(0).text("class"));
        assertTrue(requests.isEmpty(), "A fresh tile should come from the disk cache without asking the service.");
    }

    @Test
    void readsTheIndexOnlyOnce() throws Exception {
        OpenFreeMapGateway gateway = gateway();
        gateway.tile(14, 4578, 5979);
        gateway.tile(13, 2289, 2989);

        assertEquals(List.of("/planet", "/data/week-48/14/4578/5979.pbf", "/data/week-48/13/2289/2989.pbf"),
                List.copyOf(requests));
    }

    @Test
    void acceptsTilesSentWithoutCompression() throws Exception {
        uncompressed = true;

        assertEquals(1, gateway().tile(14, 4578, 5979).layer("water").features.size());
    }

    @Test
    void expiredTilesAreConditionallyRevalidated() throws Exception {
        expireTiles = true;
        gateway().tile(14, 4578, 5979);
        VectorTile again = gateway().tile(14, 4578, 5979);

        assertEquals("Toronto", again.layer("place").features.get(0).text("name"));
        assertEquals(List.of("\"week-48\""), List.copyOf(conditionalRequests));
    }

    @Test
    void showsTheSavedCopyWhenTheServiceIsDown() throws Exception {
        expireTiles = true;
        gateway().tile(14, 4578, 5979);
        outage = true;

        assertEquals("Toronto", gateway().tile(14, 4578, 5979).layer("place").features.get(0).text("name"));
    }

    @Test
    void reportsServiceErrors() {
        tileStatus = 503;
        assertTrue(assertThrows(IOException.class, () -> gateway().tile(14, 4578, 5979))
                .getMessage().contains("HTTP 503"));

        tileStatus = 200;
        index = "{\"tilejson\":\"3.0.0\"}";
        assertTrue(assertThrows(IOException.class, () -> gateway().tile(14, 4578, 5979))
                .getMessage().contains("did not say where its map data is"));
    }

    @Test
    void refusesTilesTheDataDoesNotHave() {
        assertThrows(IllegalArgumentException.class, () -> gateway().tile(15, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> gateway().tile(2, 4, 0));
        assertTrue(requests.isEmpty());
    }

    private String endpoint() { return "http://127.0.0.1:" + server.getAddress().getPort(); }

    private OpenFreeMapGateway gateway() {
        return new OpenFreeMapGateway(HttpClient.newHttpClient(), URI.create(endpoint() + "/planet"), cacheDirectory);
    }

    private void serveIndex(HttpExchange response) throws IOException {
        try {
            requests.add(response.getRequestURI().getPath());
            if (outage) {
                response.sendResponseHeaders(503, -1);
                return;
            }
            byte[] body = index.getBytes(StandardCharsets.UTF_8);
            response.sendResponseHeaders(200, body.length);
            response.getResponseBody().write(body);
        } finally {
            response.close();
        }
    }

    private void serveTile(HttpExchange response) throws IOException {
        try {
            requests.add(response.getRequestURI().getPath());
            String etag = response.getRequestHeaders().getFirst("If-None-Match");
            if (outage) {
                response.sendResponseHeaders(503, -1);
            } else if (etag != null) {
                conditionalRequests.add(etag);
                response.getResponseHeaders().add("Cache-Control", "public, max-age=3600");
                response.sendResponseHeaders(304, -1);
            } else if (tileStatus != 200) {
                response.sendResponseHeaders(tileStatus, -1);
            } else {
                accepted.add(String.valueOf(response.getRequestHeaders().getFirst("Accept-Encoding")));
                byte[] body = TileBytes.sampleTile();
                if (!uncompressed) {
                    ByteArrayOutputStream packed = new ByteArrayOutputStream();
                    try (GZIPOutputStream gzip = new GZIPOutputStream(packed)) { gzip.write(body); }
                    body = packed.toByteArray();
                    response.getResponseHeaders().add("Content-Encoding", "gzip");
                }
                response.getResponseHeaders().add("ETag", "\"week-48\"");
                response.getResponseHeaders().add("Cache-Control", expireTiles ? "max-age=0" : "public, max-age=3600");
                response.sendResponseHeaders(200, body.length);
                response.getResponseBody().write(body);
            }
        } finally {
            response.close();
        }
    }
}
