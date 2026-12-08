package interface_adapter.highlight_text;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Publishes the result of each highlight request. Listeners may be called from a
 * background thread.
 */
public final class HighlightTextViewModel {
  /** Property fired with a {@link HighlightTextViewModelState} after each request. */
  public static final String STATE_PROPERTY = "highlightTextState";

  /** State change event support. */
  private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
  /** Result of the most recent request, or null before the first one. */
  private HighlightTextViewModelState state;

  /** Returns the result of the most recent request, or null before the first one. */
  public HighlightTextViewModelState getState() {
    return state;
  }

  /**
   * Records and publishes the result of a request.
   *
   * @param newState the result
   */
  public void setState(final HighlightTextViewModelState newState) {
    state = newState;
    propertyChangeSupport.firePropertyChange(STATE_PROPERTY, null, newState);
  }

  /**
   * Adds a listener for highlight results.
   *
   * @param listener the listener to add
   */
  public void addPropertyChangeListener(final PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(STATE_PROPERTY, listener);
  }
}
