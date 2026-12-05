package entities;

import java.util.List;

/** A restaurant found near the user, with its location and cuisine tags. */
public class Restaurant {
    private static final double EARTH_RADIUS_KM = 6371.0;

    private final String name;
    private final double latitude;
    private final double longitude;
    private final List<String> cuisineTags;
    private final String address;

    /**
     * Creates a restaurant.
     *
     * @param name the restaurant's name
     * @param latitude the restaurant's latitude
     * @param longitude the restaurant's longitude
     * @param cuisineTags the restaurant's OpenStreetMap cuisine tags
     * @param address the restaurant's address
     */
    public Restaurant(
            String name,
            double latitude,
            double longitude,
            List<String> cuisineTags,
            String address) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.cuisineTags = List.copyOf(cuisineTags); // immutable copy
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public List<String> getCuisineTags() {
        return cuisineTags;
    }

    public String getAddress() {
        return address;
    }

    /**
     * Works out the straight-line distance from a point to this restaurant.
     *
     * @param lat the point's latitude
     * @param lon the point's longitude
     * @return the distance in km
     */
    public double distanceTo(double lat, double lon) {
        double deltaLat = Math.toRadians(lat - latitude);
        double deltaLon = Math.toRadians(lon - longitude);
        double a =
                Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                        + Math.cos(Math.toRadians(latitude))
                                * Math.cos(Math.toRadians(lat))
                                * Math.sin(deltaLon / 2)
                                * Math.sin(deltaLon / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
