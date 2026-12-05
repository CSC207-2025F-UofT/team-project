package interface_adapter.watchlist;

/**
 * Listener notified when the state in {@link WatchlistViewModel} changes.
 */
public interface WatchlistViewModelListener {
  /**
   * Invoked when the watchlist state has been updated.
   */
  void stateChanged();
}
