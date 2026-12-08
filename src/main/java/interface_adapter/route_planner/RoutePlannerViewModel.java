package interface_adapter.route_planner;

import java.util.ArrayList;
import java.util.List;

// The View Model for the route planner screen.
public class RoutePlannerViewModel {

    private final List<RoutePlannerViewModelListener> listeners = new ArrayList<>();
    private RoutePlannerState state = new RoutePlannerState();

    public RoutePlannerState getState() {
        return state;
    }

    public void setState(RoutePlannerState state) {
        this.state = state;
    }

    public void addListener(RoutePlannerViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (RoutePlannerViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
