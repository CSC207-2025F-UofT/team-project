package use_case.add_waypoint;

// The Output Boundary for the Add Waypoint Use Case.
public interface AddWaypointOutputBoundary {

    // Presents the route's main waypoints after the new one was added.
    void prepareSuccessView(AddWaypointOutputData outputData);

    // Presents why the point could not be added.
    void prepareFailView(String errorMessage);
}
