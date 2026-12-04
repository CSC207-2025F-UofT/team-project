package interface_adapter.saved_queries;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

/**
 * Stores the state of the saved queries view and notifies
 * its listeners when the state changes.
 */
public class SavedQueriesViewModel {
    public static final String VIEW_NAME = "saved queries";

    private final List<Runnable> listeners = new ArrayList<>();

    private SavedQueriesState state = new SavedQueriesState(
            Collections.emptyList(), -1, "", "");

    /**
     * Gets the current state of the saved queries view.
     * @return The current SavedQueriesState.
     */
    public SavedQueriesState getState() {
        return state;
    }

    /**
     * Updates the current state and notifies all registered listeners.
     * @param state The new state of the saved queries view.
     */
    public void setState(SavedQueriesState state) {
        this.state = state;

        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    /**
     * Registers a listener to be notified when the state changes.
     * @param listener The listener to be registered.
     */
    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    /**
     * Resets the saved queries view to its initial empty state.
     */
    public void clear() {
        setState(new SavedQueriesState(
                Collections.emptyList(), -1, "", ""));
    }
}