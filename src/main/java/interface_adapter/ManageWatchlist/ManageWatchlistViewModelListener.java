package interface_adapter.ManageWatchlist;

/**
 * Implemented by views that react to the result of
 * Manage Watchlist (add or remove).
 */
public interface ManageWatchlistViewModelListener {

    /**
     * Called whenever the presenter updates the state.
     *
     * @param state the new state
     */
    void onManageWatchlistStateChanged(ManageWatchlistState state);
}
