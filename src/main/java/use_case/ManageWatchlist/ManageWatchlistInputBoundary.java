package use_case.ManageWatchlist;

public interface ManageWatchlistInputBoundary {
    /**
     * Add a movie to the user's watchlist.
     * @param inputData Movie and Username Data to add
     */
    void add(ManageWatchlistInputData inputData);

    /**
     * Remove a movie from the user's watchlist.
     * @param inputData Movie and Username Data to remove
     */
    void remove(ManageWatchlistInputData inputData);
}
