package entity;

// A position in degrees; MongoDB stores it as GeoJSON {type: "Point", coordinates: [longitude, latitude]}.
public class Geolocation {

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

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
