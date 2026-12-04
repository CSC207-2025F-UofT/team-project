package interface_adapter.log_in;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the Log In page's state and lets the view know whenever it changes.
 */
public class LoginViewModel {
  public static final String STATE_PROPERTY = "state";
  public static final String VIEW_NAME = "log in";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private LoginState state = new LoginState();

  public LoginState getState() {
    return state;
  }

  public void setState(LoginState state) {
    this.state = state;
  }

  /** Notifies listeners that the log in state changed. */
  public void firePropertyChanged() {
    support.firePropertyChange(STATE_PROPERTY, null, state);
  }

  /** Registers a listener that is told whenever the log in state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}