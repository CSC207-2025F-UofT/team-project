package use_case.move_waypoint;

import entity.Geolocation;

import java.util.List;

// The Output Data for the Move Waypoint Use Case: the route's main waypoints, in their new order.
public class MoveWaypointOutputData {

    private final List<Geolocation> mainWaypoints;

    public MoveWaypointOutputData(List<Geolocation> mainWaypoints) {
        this.mainWaypoints = List.copyOf(mainWaypoints);
    }

    public List<Geolocation> getMainWaypoints() {
        return mainWaypoints;
    }
}
