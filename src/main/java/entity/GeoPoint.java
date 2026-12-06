package entity;

/**
 * A position on the map, in degrees.
 *
 * @param lat latitude
 * @param lng longitude
 */
public record GeoPoint(double lat, double lng) {
}
