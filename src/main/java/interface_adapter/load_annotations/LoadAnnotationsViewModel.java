package interface_adapter.load_annotations;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Collections;
import use_case.load_annotations.LoadAnnotationsOutputData;

/** Publishes annotation-load results to the view. */
public final class LoadAnnotationsViewModel {
  /** Property name published when the load state changes. */
  public static final String STATE_PROPERTY = "loadAnnotationsState";
  private final PropertyChangeSupport propertyChanges = new PropertyChangeSupport(this);
  private LoadAnnotationsViewModelState state =
      new LoadAnnotationsViewModelState(false, null, "", Collections.emptyList());

  /** Returns the current load state. */
  public LoadAnnotationsViewModelState getState() {
    return state;
  }

  /** Adds a listener for load state changes. */
  public void addPropertyChangeListener(final PropertyChangeListener listener) {
    propertyChanges.addPropertyChangeListener(STATE_PROPERTY, listener);
  }

  /** Publishes successfully loaded annotations. */
  public void showSuccess(final LoadAnnotationsOutputData outputData) {
    updateState(
        new LoadAnnotationsViewModelState(
            true,
            outputData.getDocumentId(),
            "Loaded " + outputData.getAnnotations().size() + " saved annotations",
            outputData.getAnnotations()));
  }

  /** Publishes a load failure. */
  public void showError(final String documentId, final String message) {
    updateState(
        new LoadAnnotationsViewModelState(false, documentId, message, Collections.emptyList()));
  }

  private void updateState(final LoadAnnotationsViewModelState newState) {
    state = newState;
    propertyChanges.firePropertyChange(STATE_PROPERTY, null, newState);
  }
}