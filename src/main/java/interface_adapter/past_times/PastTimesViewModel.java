package interface_adapter.past_times;

import java.util.ArrayList;
import java.util.List;

public class PastTimesViewModel {
    public static final String VIEW_NAME = "past times";
    private PastTimesState state = new PastTimesState();
    private final List<PastTimesViewModelListener> listeners = new ArrayList<>();

    public PastTimesState getState() {
        return state;
    }

    public void setState(PastTimesState state) {
        this.state = state;
    }

    public void addListener(PastTimesViewModelListener listener) {
        listeners.add(listener);
    }

    /** Update every listener of state change. Call after updating the state. */
    public void firePropertyChanged() {
        for (PastTimesViewModelListener listener : listeners) {
            listener.onStateChanged(state);
        }
    }
}
