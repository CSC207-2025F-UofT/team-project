package interface_adapter.ai_resume_tailor;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

/** Observable view model for AI resume tailoring. */
public final class TailorResumeViewModel {

  public static final String STATE_PROPERTY = "state";

  private final PropertyChangeSupport support =
      new PropertyChangeSupport(this);

  private TailorResumeState state =
      new TailorResumeState(
          null, "Select a resume to begin.", false, false);

  /** Returns the current presentation state. */
  public TailorResumeState getState() {
    return state;
  }

  /** Updates the state and notifies registered listeners. */
  public void setState(TailorResumeState newState) {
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