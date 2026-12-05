package interface_adapter.resume;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Completed Resume View.
 */
public class CompletedResumeViewModel {

  public static final String TITLE_LABEL = "Resume Completed";
  public static final String NAME_LABEL = "Resume Name";
  public static final String DATE_LABEL = "Date Created";
  public static final String VIEW_BUTTON_LABEL = "View PDF";
  public static final String SAVE_BUTTON_LABEL = "Save Resume";
  public static final String BACK_BUTTON_LABEL = "Back";

  private final List<CompletedResumeViewModelListener> listeners =
      new ArrayList<>();

  private CompletedResumeState state = new CompletedResumeState();

  public CompletedResumeState getState() {
    return state;
  }

  public void setState(CompletedResumeState state) {
    this.state = state;
  }

  /**
   * Registers a listener for state changes.
   *
   * @param listener the listener to add
   */
  public void addListener(CompletedResumeViewModelListener listener) {
    listeners.add(listener);
  }

  /** Notifies every registered listener that the state has changed. */
  public void notifyListeners() {
    for (CompletedResumeViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
