package interface_adapter.Annotation;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Stores and publishes the current annotation operation state.
 */
public final class AnnotationViewModel {
  public static final String STATE_PROPERTY = "annotationState";

  private String message = "";
  private boolean success;
  private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);

  /**
   * Represents the current annotation status.
   */
  public static final class AnnotationState {
    private final String message;
    private final boolean success;

    /**
     * Creates an immutable annotation state.
     * @param message the status message
     * @param success whether the operation succeeded
     */
    public AnnotationState(String message, boolean success) {
      this.message = message;
      this.success = success;
    }

    public String getMessage() {
      return message;
    }

    public boolean isSuccess() {
      return success;
    }
  }

  public String getMessage() {
    return message;
  }

  public boolean isSuccess() {
    return success;
  }

  public AnnotationState getState() {
    return new AnnotationState(message, success);
  }

  /**
   * Adds a listener for annotation state changes.
   * @param listener the listener to add
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(STATE_PROPERTY, listener);
  }

  /**
   * Removes a listener for annotation state changes.
   * @param listener the listener to remove
   */
  public void removePropertyChangeListener(PropertyChangeListener listener) {
    propertyChangeSupport.removePropertyChangeListener(STATE_PROPERTY, listener);
  }

  /**
   * Records a successful annotation operation.
   * @param value the success message
   */
  public void showSuccess(String value) {
    updateState(value, true);
  }

  /**
   * Records a failed annotation operation.
   * @param value the error message
   */
  public void showError(String value) {
    updateState(value, false);
  }

  private void updateState(String value, boolean newSuccess) {
    AnnotationState previousState = getState();
    message = value;
    success = newSuccess;
    propertyChangeSupport.firePropertyChange(STATE_PROPERTY, previousState, getState());
  }
}
