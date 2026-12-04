package interface_adapter.sign_up;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the Sign Up page's state and lets the view know whenever it changes.
 */
public class SignUpViewModel {
  public static final String STATE_PROPERTY = "state";
  public static final String VIEW_NAME = "sign up";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private SignUpState state = new SignUpState();

  public SignUpState getState() {
    return state;
  }

  public void setState(SignUpState state) {
    this.state = state;
  }

  /** Notifies listeners that the sign up state changed. */
  public void firePropertyChanged() {
    support.firePropertyChange(STATE_PROPERTY, null, state);
  }

  /** Registers a listener that is told whenever the sign up state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}