package data_access;

import entity.Location;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class GeoapifyMapGatewayIT {
    @Test
    void realApiFindsPlaceAndDrawsMap() throws IOException {
        String key = System.getenv("GEOAPIFY_API_KEY");
        assumeTrue(key != null && !key.isBlank(), "GEOAPIFY_API_KEY is not set");
        GeoapifyMapGateway gateway = new GeoapifyMapGateway(key);

        Location place = gateway.findPlace("CN Tower, Toronto");

        assertNotNull(place);
        assertEquals(43.64, place.getLatitude(), 0.05);
        byte[] pngSignature = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        assertArrayEquals(pngSignature, Arrays.copyOf(gateway.getMapImage(place), 8));
    }
}
