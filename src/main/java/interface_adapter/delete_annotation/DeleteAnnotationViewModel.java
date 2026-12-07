package interface_adapter.delete_annotation;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Publishes delete annotation results to the view. */
public final class DeleteAnnotationViewModel {
  /** Property published when a delete result changes. */
  public static final String STATE_PROPERTY = "deleteAnnotationState";
  private final PropertyChangeSupport propertyChanges = new PropertyChangeSupport(this);
  private DeleteAnnotationViewModelState state =
      new DeleteAnnotationViewModelState(false, "", null);

  /** Returns the current immutable state. */
  public DeleteAnnotationViewModelState getState() {
    return state;
  }

  /** Adds a listener for delete state changes. */
  public void addPropertyChangeListener(final PropertyChangeListener listener) {
    propertyChanges.addPropertyChangeListener(STATE_PROPERTY, listener);
  }

  /** Publishes a successful deletion. */
  public void showSuccess(final String annotationId) {
    updateState(new DeleteAnnotationViewModelState(true, "Annotation deleted", annotationId));
  }

  /** Publishes a deletion failure. */
  public void showError(final String message) {
    updateState(new DeleteAnnotationViewModelState(false, message, null));
  }

  private void updateState(final DeleteAnnotationViewModelState newState) {
    final DeleteAnnotationViewModelState oldState = state;
    state = newState;
    propertyChanges.firePropertyChange(STATE_PROPERTY, oldState, newState);
  }
}