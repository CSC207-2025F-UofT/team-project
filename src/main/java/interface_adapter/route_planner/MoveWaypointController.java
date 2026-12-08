package interface_adapter.route_planner;

import use_case.move_waypoint.MoveWaypointInputBoundary;
import use_case.move_waypoint.MoveWaypointInputData;

// The Controller for the Move Waypoint Use Case.
public class MoveWaypointController {

    private final MoveWaypointInputBoundary moveWaypointInteractor;

    public MoveWaypointController(MoveWaypointInputBoundary moveWaypointInteractor) {
        this.moveWaypointInteractor = moveWaypointInteractor;
    }

    // Moves the waypoint at position fromIndex in the list to position toIndex.
    public void execute(int fromIndex, int toIndex) {
        moveWaypointInteractor.execute(new MoveWaypointInputData(fromIndex, toIndex));
    }
}
