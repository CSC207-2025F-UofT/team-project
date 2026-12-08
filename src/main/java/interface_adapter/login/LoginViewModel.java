package interface_adapter.login;

import java.util.ArrayList;
import java.util.List;

public class LoginViewModel {
    public static final String VIEW_NAME = "log in";

    private LoginState state = new LoginState();
    private final List<LoginViewModelListener> listeners = new ArrayList<>();

    public LoginState getState() {
        return state;
    }

    public void setState(LoginState state) {
        this.state = state;
    }

    public void addListener(LoginViewModelListener listener) {
        listeners.add(listener);
    }

    public void fireStateChanged() {
        for (LoginViewModelListener listener : listeners) {
            listener.loginStateChanged(state);
        }
    }
}