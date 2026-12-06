package use_case.add_waypoint;

// The Output Data for the Add Waypoint Use Case.
public class AddWaypointOutputData {

    private final double latitude;
    private final double longitude;
    private final int waypointCount;

    public AddWaypointOutputData(double latitude, double longitude, int waypointCount) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.waypointCount = waypointCount;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public int getWaypointCount() {
        return waypointCount;
    }
}
