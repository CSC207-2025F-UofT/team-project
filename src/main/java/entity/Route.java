package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

// A walking route, mirroring a document in the MongoDB Routes collection.
public class Route {

    private final String id;
    private final String name;
    private final List<Waypoint> geolocationPoints;
    private final long runDuration;
    private final int completionCount;

    // A new, unsaved route with no points yet.
    public Route(String name) {
        this(null, name, new ArrayList<>(), 0, 0);
    }

    // id is the document's _id as a hex string (null until saved); runDuration is in seconds.
    public Route(String id, String name, List<Waypoint> geolocationPoints, long runDuration, int completionCount) {
        this.id = id;
        this.name = name;
        this.geolocationPoints = new ArrayList<>(geolocationPoints);
        this.runDuration = runDuration;
        this.completionCount = completionCount;
    }

    public void addWaypoint(Waypoint waypoint) {
        geolocationPoints.add(waypoint);
    }

    // The mean position of all points (the averageGeolocation field), or empty if there are no points.
    public Optional<Geolocation> getAverageGeolocation() {
        if (geolocationPoints.isEmpty()) {
            return Optional.empty();
        }
        final double latitude = geolocationPoints.stream()
                .mapToDouble(point -> point.getLocation().getLatitude()).average().getAsDouble();
        final double longitude = geolocationPoints.stream()
                .mapToDouble(point -> point.getLocation().getLongitude()).average().getAsDouble();
        return Optional.of(new Geolocation(latitude, longitude));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Waypoint> getGeolocationPoints() {
        return Collections.unmodifiableList(geolocationPoints);
    }

    public long getRunDuration() {
        return runDuration;
    }

    public int getCompletionCount() {
        return completionCount;
    }
}
