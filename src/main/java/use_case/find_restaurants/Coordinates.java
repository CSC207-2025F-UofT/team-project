package use_case.find_restaurants;

/** A point on the map, with a readable name. */
public class Coordinates {
    private final double latitude;
    private final double longitude;
    private final String displayName;

    /**
     * Creates a point.
     *
     * @param latitude the latitude
     * @param longitude the longitude
     * @param displayName a readable name for the point
     */
    public Coordinates(double latitude, double longitude, String displayName) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.displayName = displayName == null ? "" : displayName;
    }

    /** Keeps existing two-argument calls (and tests) compiling. */
    public Coordinates(double latitude, double longitude) {
        this(latitude, longitude, "");
    }

    /**
     * Returns the latitude.
     *
     * @return the latitude
     */
    public double latitude() {
        return latitude;
    }

    /**
     * Returns the longitude.
     *
     * @return the longitude
     */
    public double longitude() {
        return longitude;
    }

    /**
     * Returns the point's readable name.
     *
     * @return the name, or an empty string
     */
    public String displayName() {
        return displayName;
    }
}
