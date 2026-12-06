package use_case.add_waypoint;

// The Input Data for the Add Waypoint Use Case.
public class AddWaypointInputData {

    private final double latitude;
    private final double longitude;

    public AddWaypointInputData(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    double getLatitude() {
        return latitude;
    }

    double getLongitude() {
        return longitude;
    }
}
