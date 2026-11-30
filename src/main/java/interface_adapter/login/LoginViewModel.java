package interface_adapter.login;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import use_case.login.LoginOutputData;

public class LoginViewModel {
    public static final String LOGIN_RESULT_PROPERTY = "loginResult";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private LoginOutputData loggedInUser;
    private String message;

    public LoginOutputData getLoggedInUser() {
        return loggedInUser;
    }

    public void setLoggedInUser(LoginOutputData loggedInUser) {
        this.loggedInUser = loggedInUser;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void fireLoginResult() {
        support.firePropertyChange(LOGIN_RESULT_PROPERTY, null, this);
    }

    public void addListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}