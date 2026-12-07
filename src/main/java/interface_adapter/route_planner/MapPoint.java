package interface_adapter.route_planner;

// A position on the path line, as the route planner screen draws it.
public class MapPoint {

    private final double latitude;
    private final double longitude;

    public MapPoint(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
