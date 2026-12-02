package interface_adapter.search_tracks;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Search Results View.
 */
public class SearchResultsViewModel {

  private final List<SearchResultsViewModelListener> listeners = new ArrayList<>();

  private SearchResultsState state = new SearchResultsState();

  public SearchResultsState getState() {
    return this.state;
  }

  public void setState(SearchResultsState state) {
    this.state = state;
  }

  /**
   * Registers a listener to be told when the state changes.
   *
   * @param listener the listener to add
   */
  public void addListener(SearchResultsViewModelListener listener) {
    listeners.add(listener);
  }

  /**
   * Tells every listener that the state has changed.
   */
  public void notifyStateChanged() {
    for (SearchResultsViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
