package interface_adapter.route_planner;

// Implemented by views that redraw when the route planner state changes.
public interface RoutePlannerViewModelListener {

    void stateChanged();
}
