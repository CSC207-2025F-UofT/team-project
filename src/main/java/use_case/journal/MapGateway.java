package use_case.journal;

import entity.Location;

import java.io.IOException;

/**
 * Looks up places and draws maps (Geoapify in the real app).
 * Implementations throw an IOException whose message can be shown to the user.
 */
public interface MapGateway {

    // Returns the best match for what the user typed, or null if nothing matches.
    Location findPlace(String query) throws IOException;

    // Returns a PNG map centred on the location, with a marker.
    byte[] getMapImage(Location location) throws IOException;
}
