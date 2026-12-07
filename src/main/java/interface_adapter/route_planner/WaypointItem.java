package interface_adapter.route_planner;

// One main waypoint as the route planner screen shows it: its role ("Start", "Stop 1", "End") and position.
public class WaypointItem {

    private final String role;
    private final double latitude;
    private final double longitude;

    public WaypointItem(String role, double latitude, double longitude) {
        this.role = role;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getRole() {
        return role;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
