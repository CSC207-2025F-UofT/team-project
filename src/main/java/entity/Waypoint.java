package entity;

import java.time.Instant;

// One entry of a route's geolocationPoints: where the point is and when it was recorded.
public class Waypoint {

    private final Geolocation location;
    private final Instant timestamp;

    public Waypoint(Geolocation location, Instant timestamp) {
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
