package use_case.move_waypoint;

// Input Boundary for reordering the main waypoints of the route being planned.
public interface MoveWaypointInputBoundary {

    void execute(MoveWaypointInputData inputData);
}
