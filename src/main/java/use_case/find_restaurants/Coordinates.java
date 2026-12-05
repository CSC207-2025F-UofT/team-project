package use_case.find_restaurants;

public class Coordinates {
    private final double latitude;
    private final double longitude;
    private final String displayName;

    public Coordinates(double latitude, double longitude, String displayName) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.displayName = displayName == null ? "" : displayName;
    }

    /** Keeps existing two-argument calls (and tests) compiling. */
    public Coordinates(double latitude, double longitude) {
        this(latitude, longitude, "");
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }

    public String displayName() {
        return displayName;
    }
}
