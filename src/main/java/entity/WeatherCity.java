package entity;

import java.util.Objects;

/** An immutable city selection; coordinates distinguish locations with the same name. */
public final class WeatherCity {
    private final String name;
    private final String region;
    private final String country;
    private final double latitude;
    private final double longitude;

    public WeatherCity(String name, String region, String country, double latitude, double longitude) {
        this.name = Objects.requireNonNull(name).strip();
        this.region = Objects.requireNonNull(region).strip();
        this.country = Objects.requireNonNull(country).strip();
        if (this.name.isEmpty()) {
            throw new IllegalArgumentException("City name is required");
        }
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("City coordinates are out of range");
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public String getCountry() {
        return country;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
