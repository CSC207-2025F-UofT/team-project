package interface_adapter.login;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Stores login state and notifies the login view of changes.
 */
public class LoginViewModel {

    public static final String VIEW_NAME = "login";

    private LoginState state = new LoginState();

    private final List<LoginViewModelListener> listeners =
            new ArrayList<>();

    public LoginState getState() {
        return state;
    }

    public void setState(LoginState state) {
        this.state = Objects.requireNonNull(
                state, "Login state cannot be null.");
    }

    public void addListener(LoginViewModelListener listener) {
        listeners.add(Objects.requireNonNull(
                listener, "Login listener cannot be null."));
    }

    public void notifyStateChanged() {
        for (LoginViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}