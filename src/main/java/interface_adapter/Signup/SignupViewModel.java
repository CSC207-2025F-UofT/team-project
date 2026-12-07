
package interface_adapter.Signup;

import java.util.ArrayList;
import java.util.List;

/**
 * Exposes signup state and notifies listeners when it changes.
 */
public class SignupViewModel {

    /**
     * The registered listeners for state changes.
     */
    private final List<SignupViewModelListener> listeners =
            new ArrayList<>();

    /**
     * The name of the signup view.
     */
    public static final String VIEW_NAME = "sign up";

    /**
     * The current signup state.
     */
    private SignupState state = new SignupState();

    /**
     * Returns the current view model state.
     *
     * @return the current state object
     */
    public SignupState getState() {
        return this.state;
    }

    /**
     * Replaces the current view model state.
     *
     * @param newState the new view model state
     */
    public void setState(final SignupState newState) {
        this.state = newState;
    }

    /**
     * Registers a listener for view model state changes.
     *
     * @param listener the listener to notify on state changes
     */
    public void addListener(final SignupViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view model state changed.
     */
    public void notifyStateChanged() {
        for (SignupViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
