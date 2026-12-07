package use_case.ManageWatchlist;

/**
 * Input boundary for the Manage Watchlist use case.
 */
public interface ManageWatchlistInputBoundary {

    /**
     * Adds a movie to the user's watchlist.
     *
     * @param inputData the movie and username data to add
     */
    void add(ManageWatchlistInputData inputData);

    /**
     * Removes a movie from the user's watchlist.
     *
     * @param inputData the movie and username data to remove
     */
    void remove(ManageWatchlistInputData inputData);
}
