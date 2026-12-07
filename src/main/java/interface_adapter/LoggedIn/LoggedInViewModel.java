
package interface_adapter.LoggedIn;

import java.util.ArrayList;
import java.util.List;

/**
 * Exposes logged-in user state and notifies registered listeners.
 */
public class LoggedInViewModel {

    /**
     * The registered listeners for state changes.
     */
    private final List<LoggedInViewModelListener> listeners =
            new ArrayList<>();

    /**
     * The name of the logged-in view.
     */
    public static final String VIEW_NAME = "logged in";

    /**
     * The current logged-in user state.
     */
    private LoggedInState state = new LoggedInState();

    /**
     * Returns the current view model state.
     *
     * @return the current logged-in state
     */
    public LoggedInState getState() {
        return this.state;
    }

    /**
     * Replaces the current view model state.
     *
     * @param newState the new logged-in state
     */
    public void setState(final LoggedInState newState) {
        this.state = newState;
    }

    /**
     * Registers a listener for view model state changes.
     *
     * @param listener the listener to notify on state changes
     */
    public void addListener(final LoggedInViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state changed.
     */
    public void notifyStateChanged() {
        for (LoggedInViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    /**
     * Notifies all registered listeners of a password change.
     */
    public void notifyPasswordChangeUpdate() {
        for (LoggedInViewModelListener listener : listeners) {
            listener.passwordChanged();
        }
    }
}
