package interface_adapter.recommendations;

import java.util.ArrayList;
import java.util.List;

/** Holds the recommendations state and tells the view when it changes. */
public class RecommendationsViewModel {

  public static final String TITLE_LABEL = "Movie Diary - Recommendations";
  public static final String VIEW_NAME = "recommendations";

  private final List<RecommendationsViewModelListener> listeners = new ArrayList<>();

  private RecommendationsState state = new RecommendationsState();

  /**
   * Returns the current state.
   *
   * @return the state
   */
  public RecommendationsState getState() {
    return this.state;
  }

  /**
   * Replaces the current state.
   *
   * @param state the new state
   */
  public void setState(RecommendationsState state) {
    this.state = state;
  }

  /**
   * Registers a listener to be told when the state changes.
   *
   * @param listener the listener to add
   */
  public void addListener(RecommendationsViewModelListener listener) {
    listeners.add(listener);
  }

  /** Tells every listener that the state changed. */
  public void notifyStateChanged() {
    for (RecommendationsViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
