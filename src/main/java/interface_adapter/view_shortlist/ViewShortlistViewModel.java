package interface_adapter.view_shortlist;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Objects;

/** View model for the View Shortlist use case. */
public final class ViewShortlistViewModel {

  public static final String STATE_PROPERTY = "state";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);

  private ViewShortlistState state =
      new ViewShortlistState(List.of(), "", false, false);

  /** Returns the current presentation state. */
  public ViewShortlistState getState() {
    return state;
  }

  /** Updates the state and notifies registered listeners. */
  public void setState(ViewShortlistState newState) {
    state = Objects.requireNonNull(newState);
    support.firePropertyChange(STATE_PROPERTY, null, newState);
  }

  /** Registers a listener for presentation state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }

  /** Removes a previously registered listener. */
  public void removePropertyChangeListener(PropertyChangeListener listener) {
    support.removePropertyChangeListener(listener);
  }
}