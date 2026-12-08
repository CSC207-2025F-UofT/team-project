package use_case.add_waypoint;

import entity.Geolocation;

import java.util.List;

// The Output Data for the Add Waypoint Use Case: the route's main waypoints, in order.
public class AddWaypointOutputData {

    private final List<Geolocation> mainWaypoints;

    public AddWaypointOutputData(List<Geolocation> mainWaypoints) {
        this.mainWaypoints = List.copyOf(mainWaypoints);
    }

    public List<Geolocation> getMainWaypoints() {
        return mainWaypoints;
    }
}
