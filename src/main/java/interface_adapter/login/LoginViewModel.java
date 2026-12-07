package interface_adapter.login;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the Login View.
 */
public class LoginViewModel {

    public static final String TITLE_LABEL = "Log In";
    public static final String USERNAME_LABEL = "Username";
    public static final String PASSWORD_LABEL = "Password";
    public static final String LOGIN_BUTTON_LABEL = "Log in";
    public static final String TO_SIGNUP_BUTTON_LABEL = "Back to Sign Up";
    public static final String CREATE_SHARED_BUTTON_LABEL = "Create shared doc";
    public static final String JOIN_SHARED_BUTTON_LABEL = "Join shared doc";
    public static final String DOCUMENT_NAME_LABEL = "Document name";
    public static final String DOCUMENT_PASSWORD_LABEL = "Document password";

    public static final String VIEW_NAME = "log in";

    private final List<LoginViewModelListener> listeners = new ArrayList<>();

    private LoginState state = new LoginState();

    public LoginState getState() {
        return this.state;
    }

    public void setState(LoginState state) {
        this.state = state;
    }

    public void addListener(LoginViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (LoginViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
