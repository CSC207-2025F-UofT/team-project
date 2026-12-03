package adapters.signup;

import adapters.ViewModel;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * ViewModel for the Signup use case.
 *
 * <p>Pure state container. Written by {@code SignupPresenter}, read by {@code SignupView}.
 * Contains no business logic, no I/O, and no framework imports.
 *
 * <p>Named package {@code adapters} because the ViewModel is a data structure
 * belonging to the Interface Adapters layer.
 */
public class SignupViewModel extends ViewModel {
    public static final String TITLE_LABEL = "Signup";
    public static final String USERNAME_LABEL = "Username";
    public static final String PASSWORD_LABEL = "Password";

    public static final String Signup_BUTTON_LABEL = "Sign up";
    public static final String Login_BUTTON_LABEL = "Log in";

    private SignupState state = new SignupState();

    public SignupViewModel() {
        super("Sign up");
    }

    public void setState(SignupState state) {
        this.state = state;
    }

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    public void firePropertyChanged() {
        support.firePropertyChange("state", null, this.state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public SignupState getState() {
        return state;
    }
}