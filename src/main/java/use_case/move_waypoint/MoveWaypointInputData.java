package use_case.move_waypoint;

// The Input Data for the Move Waypoint Use Case: which waypoint moves, and to which position.
public class MoveWaypointInputData {

    private final int fromIndex;
    private final int toIndex;

    public MoveWaypointInputData(int fromIndex, int toIndex) {
        this.fromIndex = fromIndex;
        this.toIndex = toIndex;
    }

    int getFromIndex() {
        return fromIndex;
    }

    int getToIndex() {
        return toIndex;
    }
}
