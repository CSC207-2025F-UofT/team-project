
package interface_adapter.CommentsAndRatings;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the current CommentsAndRatings state
 * and notifies the registered listeners.
 */
public class CommentsAndRatingsViewModel {

    /**
     * The registered listeners for state changes.
     */
    private List<CommentsAndRatingsViewModelListener> listeners =
            new ArrayList<>();

    /**
     * The name of the reviews view.
     */
    public static final String VIEW_NAME = "reviews";

    /**
     * The current CommentsAndRatings state.
     */
    private CommentsAndRatingsState state = new CommentsAndRatingsState();

    /**
     * Returns the current view model state.
     *
     * @return the current state object
     */
    public CommentsAndRatingsState getState() {
        return this.state;
    }

    /**
     * Replaces the current view model state.
     *
     * @param newState the new view model state
     */
    public void setState(final CommentsAndRatingsState newState) {
        this.state = newState;
    }

    /**
     * Registers a listener for view model state changes.
     *
     * @param listener the listener to notify on state changes
     */
    public void addListener(
            final CommentsAndRatingsViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view model state changed.
     */
    public void notifyStateChanged() {
        for (CommentsAndRatingsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
