package interface_adapter.route_planner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// The state for the Route Planner View Model: the main waypoints in order, their place names, the path line,
// the time/distance summary, the saved name and save message, and the last error.
// Place names and the path arrive from background threads; place names are only kept here, not in the database.
public class RoutePlannerState {

    private static final String LOOKING_UP = "Finding place name...";

    private List<WaypointItem> waypoints = new ArrayList<>();
    private final Map<List<Double>, String> placeNames = new ConcurrentHashMap<>();
    private List<MapPoint> path = List.of();
    private String routeSummary;
    private String routeName = "";
    private String saveStatus;
    private String error;
    private String username;

    // The logged-in user, who owns the routes saved from this screen.
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<WaypointItem> getWaypoints() {
        return waypoints;
    }

    public void setWaypoints(List<WaypointItem> waypoints) {
        this.waypoints = waypoints;
    }

    // Side panel text, e.g. "King's College Circle (Start)".
    public String labelOf(WaypointItem waypoint) {
        final String placeName = placeNames.getOrDefault(
                positionOf(waypoint.getLatitude(), waypoint.getLongitude()), LOOKING_UP);
        return placeName + " (" + waypoint.getRole() + ")";
    }

    // True only the first time it is called for a position, so each place name is looked up once.
    public boolean startPlaceNameLookup(double latitude, double longitude) {
        return placeNames.putIfAbsent(positionOf(latitude, longitude), LOOKING_UP) == null;
    }

    public void setPlaceName(double latitude, double longitude, String placeName) {
        placeNames.put(positionOf(latitude, longitude), placeName);
    }

    public List<MapPoint> getPath() {
        return path;
    }

    public void setPath(List<MapPoint> path) {
        this.path = path;
    }

    // e.g. "Estimated walking time: 40 min (3.3 km)", or null when there is no route yet.
    public String getRouteSummary() {
        return routeSummary;
    }

    public void setRouteSummary(String routeSummary) {
        this.routeSummary = routeSummary;
    }

    // The name the route was last saved under, or "" if it has not been saved.
    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    // e.g. "Saved "Morning loop"", or null when there is nothing to report.
    public String getSaveStatus() {
        return saveStatus;
    }

    public void setSaveStatus(String saveStatus) {
        this.saveStatus = saveStatus;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    private static List<Double> positionOf(double latitude, double longitude) {
        return List.of(latitude, longitude);
    }
}
