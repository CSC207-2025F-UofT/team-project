package data_access;

import entity.Location;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class GeoapifyMapGatewayTest {

    @Test
    void testParsesFirstResult() throws IOException {
        String json = "{\"results\": [{\"formatted\": \"CN Tower, Toronto, ON, Canada\","
                + " \"lat\": 43.6425637, \"lon\": -79.3870872},"
                + " {\"formatted\": \"Second match\", \"lat\": 1, \"lon\": 2}]}";

        assertEquals(new Location("CN Tower, Toronto, ON, Canada", 43.6425637, -79.3870872),
                GeoapifyMapGateway.parsePlace(json));
    }

    @Test
    void testNoResultsMeansNotFound() throws IOException {
        assertNull(GeoapifyMapGateway.parsePlace("{\"results\": []}"));
    }

    @Test
    void testUnexpectedReplyIsAnError() {
        assertThrows(IOException.class,
                () -> GeoapifyMapGateway.parsePlace("{\"error\": \"Unauthorized\"}"));
        assertThrows(IOException.class,
                () -> GeoapifyMapGateway.parsePlace("not json"));
    }

    @Test
    void testMissingKeyGivesClearMessage() {
        IOException error = assertThrows(IOException.class,
                () -> new GeoapifyMapGateway(null).findPlace("Toronto"));

        assertEquals("Location search is unavailable: no Geoapify API key is set.",
                error.getMessage());
    }

    @Test
    void requestsPlaceAndReturnsMapBytes() throws IOException {
        try (FixtureHttpServer server = new FixtureHttpServer()) {
            server.respond("/search", 200,
                    "{\"results\":[{\"formatted\":\"CN Tower\",\"lat\":43.64,\"lon\":-79.39}]}");
            byte[] map = {(byte) 0x89, 'P', 'N', 'G'};
            server.respond("/map", 200, map);
            GeoapifyMapGateway gateway = new GeoapifyMapGateway(
                    "test-key", server.url("/search"), server.url("/map"));

            Location place = gateway.findPlace("CN Tower & Toronto");

            assertEquals(new Location("CN Tower", 43.64, -79.39), place);
            assertEquals("text=CN+Tower+%26+Toronto&limit=1&format=json&apiKey=test-key",
                    server.nextRequest().getRawQuery());
            assertArrayEquals(map, gateway.getMapImage(place));
            String query = server.nextRequest().getQuery();
            assertTrue(query.contains("format=png"));
            assertTrue(query.contains("center=lonlat:-79.390000,43.640000"));
        }
    }

    @Test
    void reportsHttpErrorWithoutExposingApiKey() throws IOException {
        try (FixtureHttpServer server = new FixtureHttpServer()) {
            server.respond("/search", 403, "Forbidden");
            GeoapifyMapGateway gateway = new GeoapifyMapGateway(
                    "test-key", server.url("/search"), server.url("/map"));

            IOException error = assertThrows(IOException.class, () -> gateway.findPlace("Toronto"));

            assertEquals("The map service returned an error (HTTP 403).", error.getMessage());
        }
    }
}
