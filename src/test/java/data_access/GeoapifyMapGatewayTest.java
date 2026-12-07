package data_access;

import entity.Location;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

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

    // Calls the real Geoapify API. Skipped unless GEOAPIFY_API_KEY is set.
    @Test
    void testRealApiFindsPlaceAndDrawsMap() throws IOException {
        String key = System.getenv("GEOAPIFY_API_KEY");
        assumeTrue(key != null && !key.trim().isEmpty(), "GEOAPIFY_API_KEY is not set");

        GeoapifyMapGateway gateway = new GeoapifyMapGateway(key);

        Location place = gateway.findPlace("CN Tower, Toronto");
        assertNotNull(place);
        assertEquals(43.64, place.getLatitude(), 0.05);

        // Every PNG file starts with the bytes 0x89 'P' 'N' 'G'.
        byte[] map = gateway.getMapImage(place);
        assertEquals((byte) 0x89, map[0]);
        assertEquals('P', map[1]);
    }
}
