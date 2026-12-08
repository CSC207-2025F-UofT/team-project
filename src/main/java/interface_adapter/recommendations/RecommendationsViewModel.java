package interface_adapter.recommendations;

import interface_adapter.route_planner.MapPoint;

import java.util.ArrayList;
import java.util.List;

// The View Model for the routes screen: one list of routes per tab, and a message while loading or on errors.
public class RecommendationsViewModel {

    // One listed route: its label and the path line to draw on the map.
    public record RouteItem(String label, List<MapPoint> path) {
    }

    private final List<Runnable> listeners = new ArrayList<>();
    private List<RouteItem> yourRoutes = List.of();
    private List<RouteItem> recommendedRoutes = List.of();
    private List<RouteItem> hikerRoutes = List.of();
    private String message;

    public List<RouteItem> getYourRoutes() {
        return yourRoutes;
    }

    public void setYourRoutes(List<RouteItem> yourRoutes) {
        this.yourRoutes = yourRoutes;
    }

    // Routes like the user's own, then popular routes nearby.
    public List<RouteItem> getRecommendedRoutes() {
        return recommendedRoutes;
    }

    public void setRecommendedRoutes(List<RouteItem> recommendedRoutes) {
        this.recommendedRoutes = recommendedRoutes;
    }

    // The routes of hikers who walk like the user.
    public List<RouteItem> getHikerRoutes() {
        return hikerRoutes;
    }

    public void setHikerRoutes(List<RouteItem> hikerRoutes) {
        this.hikerRoutes = hikerRoutes;
    }

    // e.g. "Could not load routes: ...", or null when everything loaded.
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
