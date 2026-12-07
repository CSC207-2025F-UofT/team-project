package interface_adapter.Poster;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * ViewModel for displaying movie posters.
 */
public final class PosterViewModel {

  /** Property name fired when the poster state is updated. */
  public static final String POSTER_UPDATED_PROPERTY = "posterUpdated";

  /** The current state held by this ViewModel. */
  private PosterState state = new PosterState();

  /** Support object for managing property change listeners. */
  private final PropertyChangeSupport support =
      new PropertyChangeSupport(this);

  /**
   * Returns the current PosterState.
   *
   * @return the current state
   */
  public PosterState getState() {
    return state;
  }

  /**
   * Sets the current PosterState.
   *
   * @param newState the new state to set
   */
  public void setState(final PosterState newState) {
    this.state = newState;
  }

  /**
   * Fires a property change event notifying listeners that the state changed.
   */
  public void firePropertyChanged() {
    support.firePropertyChange(POSTER_UPDATED_PROPERTY, null, this.state);
  }

  /**
   * Registers a PropertyChangeListener to receive state updates.
   *
   * @param listener the listener to add
   */
  public void addPropertyChangeListener(
      final PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
