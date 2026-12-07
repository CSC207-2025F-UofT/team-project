package use_case.save_route;

import entity.Route;

import java.io.IOException;

// Stores routes; implemented in data_access.
public interface SaveRouteDataAccessInterface {

    // Stores the route, replacing its earlier copy if it was saved before, and returns its id.
    // Throws IOException if the storage cannot be reached.
    String save(Route route) throws IOException;
}
