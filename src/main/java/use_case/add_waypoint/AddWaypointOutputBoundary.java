package use_case.add_waypoint;

// The Output Boundary for the Add Waypoint Use Case.
public interface AddWaypointOutputBoundary {

    // Presents the added point and the route's new size.
    void prepareSuccessView(AddWaypointOutputData outputData);

    // Presents why the point could not be added.
    void prepareFailView(String errorMessage);
}
