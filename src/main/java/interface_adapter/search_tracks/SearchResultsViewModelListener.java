package interface_adapter.search_tracks;

/**
 * Listens for changes to the {@link SearchResultsViewModel}.
 */
public interface SearchResultsViewModelListener {

  /**
   * The search results state was updated.
   */
  void stateChanged();
}
