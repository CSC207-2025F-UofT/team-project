package interface_adapter.explain_note;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Publishes explanation results as a result property and failures as an error property.
 * Listeners may be called from a background thread.
 */
public final class ExplainNoteViewModel {
  /** Property fired with an {@link ExplainNoteViewModelState} when an explanation arrives. */
  public static final String RESULT_PROPERTY = "explanationResult";
  /** Property fired with an error {@link String} when explanation fails. */
  public static final String ERROR_PROPERTY = "explanationError";

  /** State change event support. */
  private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);

  /**
   * Publishes a successful explanation.
   *
   * @param state the new state
   */
  public void showResult(final ExplainNoteViewModelState state) {
    propertyChangeSupport.firePropertyChange(RESULT_PROPERTY, null, state);
  }

  /**
   * Publishes a failure message.
   *
   * @param error the message
   */
  public void showError(final String error) {
    propertyChangeSupport.firePropertyChange(ERROR_PROPERTY, null, error);
  }

  /**
   * Adds a listener for all properties.
   *
   * @param listener the listener
   */
  public void addPropertyChangeListener(final PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(listener);
  }

  /**
   * Removes a listener.
   *
   * @param listener the listener
   */
  public void removePropertyChangeListener(final PropertyChangeListener listener) {
    propertyChangeSupport.removePropertyChangeListener(listener);
  }
}
