package interface_adapter.Login;

import java.util.ArrayList;
import java.util.List;

/**
 * Exposes login state and notifies listeners when it changes
 */

public class LoginViewModel {
    private final List<LoginViewModelListener> listeners = new ArrayList<>();
    public static final String VIEW_NAME = "log in";
    private LoginState state = new LoginState();

    /**
     * Returns the current view model state
     *
     * @return the current state object
     */
    public LoginState getState() {
        return this.state;
    }

    /**
     * Replaces the current view model state
     * @param state the new view model state
     */
    public void setState(LoginState state) {
        this.state = state;
    }

    /**
     * Registers a listener for view model state changes
     *
     * @param listener the listener to notify on state changes
     */
    public void addListener(LoginViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view model state changed
     */
    public void notifyStateChanged() {
        for (LoginViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
