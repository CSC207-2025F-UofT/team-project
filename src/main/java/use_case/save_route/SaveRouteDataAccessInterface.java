package use_case.save_route;

import entity.Route;

import java.io.IOException;

// Stores routes; implemented in data_access.
public interface SaveRouteDataAccessInterface {

    // Stores the route for the user, replacing its earlier copy if it was saved before, and returns its id.
    // Throws IOException if the storage cannot be reached or the user does not exist.
    String save(Route route, String username) throws IOException;
}
