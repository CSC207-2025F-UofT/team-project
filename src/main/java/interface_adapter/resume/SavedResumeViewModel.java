package interface_adapter.resume;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Saved Resume View.
 */
public class SavedResumeViewModel {

  public static final String TITLE_LABEL = "Saved Resumes";
  public static final String VIEW_BUTTON_LABEL = "View PDF";
  public static final String DELETE_BUTTON_LABEL = "Delete";
  public static final String BACK_BUTTON_LABEL = "Back";

  private final List<SavedResumeViewModelListener> listeners =
      new ArrayList<>();

  private SavedResumeState state = new SavedResumeState();

  public SavedResumeState getState() {
    return state;
  }

  public void setState(SavedResumeState state) {
    this.state = state;
  }

  /**
   * Registers a listener for state changes.
   *
   * @param listener the listener to add
   */
  public void addListener(SavedResumeViewModelListener listener) {
    listeners.add(listener);
  }

  /** Notifies every registered listener that the state has changed. */
  public void notifyListeners() {
    for (SavedResumeViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
