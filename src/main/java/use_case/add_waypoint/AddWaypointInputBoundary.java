package use_case.add_waypoint;

// Input Boundary for adding a waypoint to the route being planned.
public interface AddWaypointInputBoundary {

    void execute(AddWaypointInputData inputData);
}
