package use_case.AddToWatchlist;

public interface AddToWatchlistInputBoundary {
    /**
     * Execute the use case Add to Watchlist.
     * @param inputData Movie and Username Data to add
     */
    void execute(AddToWatchlistInputData inputData);

    /**
     * Remove a movie from the user's watchlist.
     * @param inputData Movie and Username Data to remove
     */
    void remove(AddToWatchlistInputData inputData);
}
