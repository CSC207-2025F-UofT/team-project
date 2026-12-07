package entity;

// A position in degrees; MongoDB stores it as GeoJSON {type: "Point", coordinates: [longitude, latitude]}.
public class Geolocation {

    private static final double EARTH_RADIUS_METRES = 6_371_000;

    private final double latitude;
    private final double longitude;

    // Throws IllegalArgumentException if the position is not on the globe.
    public Geolocation(double latitude, double longitude) {
        if (!isValid(latitude, longitude)) {
            throw new IllegalArgumentException("Position is not on the map.");
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // True if latitude is within -90..90 and longitude within -180..180.
    public static boolean isValid(double latitude, double longitude) {
        return Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180;
    }

    // Straight-line distance over the Earth's surface in metres (haversine formula).
    public double distanceTo(Geolocation other) {
        final double latitudeChange = Math.toRadians(other.latitude - latitude);
        final double longitudeChange = Math.toRadians(other.longitude - longitude);
        final double a = Math.pow(Math.sin(latitudeChange / 2), 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.pow(Math.sin(longitudeChange / 2), 2);
        return 2 * EARTH_RADIUS_METRES * Math.asin(Math.sqrt(a));
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
