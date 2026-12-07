package use_case.DisplayWatchlist;

/**
 * Input boundary for the Display Watchlist use case.
 */
public interface DisplayWatchlistInputBoundary {

    /**
     * Executes the Display Watchlist use case.
     *
     * @param inputData the username whose watchlist should be loaded
     */
    void execute(DisplayWatchlistInputData inputData);
}
