package use_case.DisplayWatchlist;

public interface DisplayWatchlistInputBoundary {
    /**
     * Execute the use case Display Watchlist.
     * @param inputData the username whose watchlist should be loaded
     */
    void execute(DisplayWatchlistInputData inputData);
}
