package interface_adapter.sign_up;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import use_case.sign_up.SignUpOutputData;

/** Publishes the result of each registration attempt to the sign-up view. */
public class SignUpViewModel {
    public static final String VIEW_NAME = "signup";
    public static final String SIGN_UP_RESULT = "signUpResult";

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private SignUpOutputData createdUser;
    private String message;

    public SignUpOutputData getCreatedUser() {
        return createdUser;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Updates the result and notifies listeners, including repeated attempts
     * that produce the same error message.
     */
    void publish(SignUpOutputData user, String message) {
        this.createdUser = user;
        this.message = message;
        changes.firePropertyChange(SIGN_UP_RESULT, null, message);
    }

    public void addListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void removeListener(PropertyChangeListener listener) {
        changes.removePropertyChangeListener(listener);
    }
}
