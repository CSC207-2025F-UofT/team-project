package use_case.search_location;

import entity.Location;

import java.io.IOException;

/**
 * Looks up places and draws maps. The use case only depends on this interface, so the real map service
 * (Geoapify) can be swapped for a fake in tests or for another provider later.
 */
public interface MapService {

    /**
     * Returns whether the service can be used, for example whether an API key is set.
     * @return true if lookups can be attempted
     */
    boolean isAvailable();

    /**
     * Finds the best match for a place the user typed.
     * @param query what the user typed, such as "CN Tower, Toronto"
     * @return the matching place, or null if nothing matches
     * @throws IOException if the service cannot be reached or rejects the request
     */
    Location findPlace(String query) throws IOException;

    /**
     * Draws a map centred on a location, with a marker on it.
     * @param location the place to show
     * @return the map image's bytes (PNG)
     * @throws IOException if the service cannot be reached or rejects the request
     */
    byte[] getMapImage(Location location) throws IOException;
}
