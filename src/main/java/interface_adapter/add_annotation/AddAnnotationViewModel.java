package interface_adapter.add_annotation;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Stores and publishes the current annotation operation state.
 */
public final class AddAnnotationViewModel {
  /** Property name published when the annotation state changes. */
  public static final String STATE_PROPERTY = "annotationState";

  /** Current status message. */
  private String message = "";
  /** Whether the most recent operation succeeded. */
  private boolean success;
  /** ID created by the most recent successful add operation. */
  private String annotationId;
  /** State change event support. */
  private final PropertyChangeSupport propertyChangeSupport =
      new PropertyChangeSupport(this);

  /** @return the current status message */
  public String getMessage() {
    return message;
  }

  /** @return whether the latest operation succeeded */
  public boolean isSuccess() {
    return success;
  }

  /** @return an immutable snapshot of the current state */
  public AddAnnotationViewModelState getState() {
    return new AddAnnotationViewModelState(message, success, annotationId);
  }

  /**
   * Adds a listener for annotation state changes.
   * @param listener the listener to add
   */
  public void addPropertyChangeListener(
      final PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(STATE_PROPERTY, listener);
  }

  /**
   * Removes a listener for annotation state changes.
   * @param listener the listener to remove
   */
  public void removePropertyChangeListener(
      final PropertyChangeListener listener) {
    propertyChangeSupport.removePropertyChangeListener(
        STATE_PROPERTY, listener);
  }

  /**
   * Records a successful annotation operation.
  * @param statusMessage the success message
   */
  public void showSuccess(final String statusMessage) {
    updateState(statusMessage, true, null);
  }

  /** Records a successful annotation add with its persisted identifier. */
  public void showAnnotationAdded(final String annotationIdentifier) {
    updateState("Annotation saved: " + annotationIdentifier, true, annotationIdentifier);
  }

  /**
   * Records a failed annotation operation.
  * @param statusMessage the error message
   */
  public void showError(final String statusMessage) {
    updateState(statusMessage, false, null);
  }

  private void updateState(
      final String statusMessage,
      final boolean operationSucceeded,
      final String addedId) {
    AddAnnotationViewModelState previousState = getState();
    message = statusMessage;
    success = operationSucceeded;
    annotationId = addedId;
    propertyChangeSupport.firePropertyChange(
        STATE_PROPERTY, null, getState());
  }
}
