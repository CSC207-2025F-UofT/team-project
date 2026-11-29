package interface_adapter.Signup;

import java.util.ArrayList;
import java.util.List;

/**
 * Exposes signup state and notifies listeners when it changes
 */
public class SignupViewModel {
    private final List<SignupViewModelListener> listeners = new ArrayList<>();
    public static final String VIEW_NAME = "sign up";
    private SignupState state = new SignupState();

    /**
     * Returns the current view model state
     *
     * @return the current state object
     */
    public SignupState getState() {
        return this.state;
    }

    /**
     * Replaces the current view model state
     *
     * @param state the new view model state
     */
    public void setState(SignupState state) {
        this.state = state;
    }

    /**
     * Registers a listener for view model state changed
     *
     * @param listener the listener to notify on state changes
     */
    public void addListener(SignupViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view model state changed
     */
    public void notifyStateChanged() {
        for (SignupViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
