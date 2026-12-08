package use_case.move_waypoint;

// The Output Boundary for the Move Waypoint Use Case.
public interface MoveWaypointOutputBoundary {

    // Presents the route's main waypoints in their new order.
    void prepareSuccessView(MoveWaypointOutputData outputData);

    // Presents why the waypoint could not be moved.
    void prepareFailView(String errorMessage);
}
