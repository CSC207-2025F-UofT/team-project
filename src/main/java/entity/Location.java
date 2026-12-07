package entity;

import java.util.Objects;

/**
 * A named place on Earth, such as where a journal entry happened.
 */
public class Location {
    private final String name;
    private final double latitude;
    private final double longitude;

    /**
     * Creates a location.
     * @param name a readable name for the place, such as "CN Tower, Toronto, ON, Canada"
     * @param latitude degrees north of the equator, from -90 to 90
     * @param longitude degrees east of Greenwich, from -180 to 180
     * @throws IllegalArgumentException if the name is blank or a coordinate is out of range
     */
    public Location(String name, double latitude, double longitude) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A location needs a name.");
        }
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        }
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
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

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Location)) {
            return false;
        }
        Location that = (Location) other;
        return name.equals(that.name)
                && Double.compare(latitude, that.latitude) == 0
                && Double.compare(longitude, that.longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, latitude, longitude);
    }
}
