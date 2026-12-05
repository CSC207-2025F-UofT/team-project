package adapters.login;

import adapters.ViewModel;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class LoginViewModel extends ViewModel<LoginState> {
    public final String TITLE_LABEL = "Log in";
    public final String USERNAME_LABEL = "Username";
    public final String PASSWORD_LABEL = "Password";

    public static final String Login_BUTTON_LABEL = "Log in";
    public static final String Signup_BUTTON_LABEL = "Sign up";

    private LoginState state = new LoginState();

    public void setState(LoginState state) {
        this.state = state;
    }

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    public void firePropertyChanged() {
        support.firePropertyChange("state", null, this.state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public LoginState getState() {
        return state;
    }

    public LoginViewModel() {
        super("Log in", new LoginState());
    }
}
