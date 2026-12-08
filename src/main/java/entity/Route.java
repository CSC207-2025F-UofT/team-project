package entity;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// A walking route, mirroring a document in the MongoDB Routes collection.
// mainWaypoints are the points the user clicks; geolocationPoints is the full path found through them.
// Methods are synchronized because the path is filled in on a background thread while the user keeps editing.
public class Route {

    private String id;
    private String name;
    private final List<Geolocation> mainWaypoints;
    private List<GeolocationPoint> geolocationPoints;
    private final long runDuration;
    private final int completionCount;

    // A new, unsaved route with no points yet.
    public Route(String name) {
        this(null, name, new ArrayList<>(), new ArrayList<>(), 0, 0);
    }

    // id is the document's _id as a hex string (null until saved); runDuration is in seconds.
    public Route(String id, String name, List<Geolocation> mainWaypoints,
                 List<GeolocationPoint> geolocationPoints, long runDuration, int completionCount) {
        this.id = id;
        this.name = name;
        this.mainWaypoints = new ArrayList<>(mainWaypoints);
        this.geolocationPoints = new ArrayList<>(geolocationPoints);
        this.runDuration = runDuration;
        this.completionCount = completionCount;
    }

    public synchronized void addMainWaypoint(Geolocation waypoint) {
        mainWaypoints.add(waypoint);
    }

    public synchronized boolean hasMainWaypointAt(int index) {
        return index >= 0 && index < mainWaypoints.size();
    }

    // Moves the main waypoint at fromIndex so that it ends up at toIndex.
    public synchronized void moveMainWaypoint(int fromIndex, int toIndex) {
        mainWaypoints.add(toIndex, mainWaypoints.remove(fromIndex));
    }

    // A path can only be found once there is a start and a finish.
    public synchronized boolean hasStartAndFinish() {
        return mainWaypoints.size() >= 2;
    }

    public synchronized void setGeolocationPoints(List<GeolocationPoint> path) {
        this.geolocationPoints = new ArrayList<>(path);
    }

    // Length of the path in metres.
    public synchronized double getPathLength() {
        double metres = 0;
        for (int i = 1; i < geolocationPoints.size(); i++) {
            metres += geolocationPoints.get(i - 1).getLocation().distanceTo(geolocationPoints.get(i).getLocation());
        }
        return metres;
    }

    // Time from the first to the last point of the path.
    public synchronized Duration getPathDuration() {
        if (geolocationPoints.size() < 2) {
            return Duration.ZERO;
        }
        return Duration.between(geolocationPoints.get(0).getTimestamp(),
                geolocationPoints.get(geolocationPoints.size() - 1).getTimestamp());
    }

    // The mean position of the path (the averageGeolocation field), or empty if there is no path yet.
    public synchronized Optional<Geolocation> getAverageGeolocation() {
        if (geolocationPoints.isEmpty()) {
            return Optional.empty();
        }
        final double latitude = geolocationPoints.stream()
                .mapToDouble(point -> point.getLocation().getLatitude()).average().getAsDouble();
        final double longitude = geolocationPoints.stream()
                .mapToDouble(point -> point.getLocation().getLongitude()).average().getAsDouble();
        return Optional.of(new Geolocation(latitude, longitude));
    }

    public synchronized String getId() {
        return id;
    }

    // Set once the route has been stored, to the id the database gave it.
    public synchronized void setId(String id) {
        this.id = id;
    }

    public synchronized String getName() {
        return name;
    }

    public synchronized void setName(String name) {
        this.name = name;
    }

    public synchronized List<Geolocation> getMainWaypoints() {
        return List.copyOf(mainWaypoints);
    }

    public synchronized List<GeolocationPoint> getGeolocationPoints() {
        return List.copyOf(geolocationPoints);
    }

    public long getRunDuration() {
        return runDuration;
    }

    public int getCompletionCount() {
        return completionCount;
    }
}
