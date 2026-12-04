package data_visualizer_app.interface_adapter.filter;

import java.util.ArrayList;
import java.util.List;

public class FilterViewModel {
    public static final String VIEW_NAME = "filter data";

    private final List<FilterViewModelListener> listeners = new ArrayList<>();
    private FilterState state = new FilterState();

    public FilterState getState() {
        return state;
    }

    /** Replaces the state and notifies every listener. */
    public void setState(FilterState state) {
        this.state = state;
        for (FilterViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public void addListener(FilterViewModelListener listener) {
        listeners.add(listener);
    }
}
