package entity;

import java.time.Instant;

// One point of a route's path (an entry of geolocationPoints): where it is and when it was recorded.
public class GeolocationPoint {

    private final Geolocation location;
    private final Instant timestamp;

    public GeolocationPoint(Geolocation location, Instant timestamp) {
        this.location = location;
        this.timestamp = timestamp;
    }

    public Geolocation getLocation() {
        return location;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
