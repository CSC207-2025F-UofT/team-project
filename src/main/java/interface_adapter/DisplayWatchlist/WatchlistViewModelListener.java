package interface_adapter.DisplayWatchlist;

/**
 * Implemented by views that display the watchlist.
 */
public interface WatchlistViewModelListener {

    /**
     * Called whenever the watchlist changes.
     *
     * @param state the new watchlist state
     */
    void onWatchlistStateChanged(WatchlistState state);
}
