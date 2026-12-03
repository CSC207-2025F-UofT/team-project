package data_access;

import app.ApiKeys;
import entity.Location;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class GeoapifyMapServiceTest {

    @Test
    void parsesFirstResult() throws IOException {
        String json = "{\"results\": [{\"formatted\": \"CN Tower, Toronto, ON, Canada\","
                + " \"lat\": 43.6425637, \"lon\": -79.3870872, \"city\": \"Toronto\"},"
                + " {\"formatted\": \"Second match\", \"lat\": 1, \"lon\": 2}], \"query\": {}}";

        Location place = GeoapifyMapService.parsePlace(json);

        assertEquals(new Location("CN Tower, Toronto, ON, Canada", 43.6425637, -79.3870872), place);
    }

    @Test
    void noResultsMeansNotFound() throws IOException {
        assertNull(GeoapifyMapService.parsePlace("{\"results\": [], \"query\": {\"text\": \"zzqx\"}}"));
    }

    @Test
    void unexpectedResponseIsAnError() {
        assertThrows(IOException.class, () -> GeoapifyMapService.parsePlace("{\"error\": \"Unauthorized\"}"));
        assertThrows(IOException.class, () -> GeoapifyMapService.parsePlace("not json"));
    }

    @Test
    void unavailableWithoutKey() {
        assertFalse(new GeoapifyMapService(null).isAvailable());
        assertFalse(new GeoapifyMapService("  ").isAvailable());
        assertThrows(IOException.class, () -> new GeoapifyMapService(null).findPlace("Toronto"));
    }

    /**
     * Calls the real Geoapify API. Skipped unless GEOAPIFY_API_KEY is set (as an environment variable or in .env).
     */
    @Test
    void realApiFindsPlaceAndDrawsMap() throws IOException {
        String key = ApiKeys.get(ApiKeys.GEOAPIFY);
        assumeTrue(key != null, "GEOAPIFY_API_KEY is not set");
        GeoapifyMapService service = new GeoapifyMapService(key);

        Location place = service.findPlace("CN Tower, Toronto");
        assertNotNull(place);
        assertTrue(place.getName().contains("Toronto"));
        assertEquals(43.64, place.getLatitude(), 0.05);

        byte[] map = service.getMapImage(place);
        // Every PNG file starts with these bytes.
        assertEquals((byte) 0x89, map[0]);
        assertEquals('P', map[1]);
        assertEquals('N', map[2]);
        assertEquals('G', map[3]);
    }
}
