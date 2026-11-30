package interface_adapter.list_marked_pets;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model of the Marked page and of every Mark button, written like the other view models in the project.
 */
public class MarkedViewModel {
    /** Name the page is registered under in the view manager. */
    public static final String VIEW_NAME = "marked";

    private final List<MarkedViewModelListener> listeners = new ArrayList<>();
    private MarkedState state = new MarkedState();

    /**
     * Returns the current state.
     *
     * @return the state
     */
    public MarkedState getState() {
        return state;
    }

    /**
     * Replaces the state. Call {@link #notifyStateChanged()} afterwards to tell the views.
     *
     * @param state the new state
     */
    public void setState(MarkedState state) {
        this.state = state;
    }

    /**
     * Registers a listener.
     *
     * @param listener the listener to notify
     */
    public void addListener(MarkedViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener the state changed.
     */
    public void notifyStateChanged() {
        for (MarkedViewModelListener listener : new ArrayList<>(listeners)) {
            listener.stateChanged();
        }
    }
}
