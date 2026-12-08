package use_case.find_path;

import entity.Geolocation;
import entity.GeolocationPoint;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

// Finds a walking path through waypoints (a routing API); implemented in data_access.
public interface RoutingDataAccessInterface {

    // The path through the waypoints in order, each point stamped with its estimated arrival time when leaving at
    // departure; empty if no walking route exists or the service cannot be reached.
    Optional<List<GeolocationPoint>> findPath(List<Geolocation> waypoints, Instant departure);
}
