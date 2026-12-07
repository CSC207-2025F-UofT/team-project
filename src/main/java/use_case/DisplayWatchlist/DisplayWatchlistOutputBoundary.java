package use_case.DisplayWatchlist;

/**
 * Output boundary for the Display Watchlist use case.
 */
public interface DisplayWatchlistOutputBoundary {

    /**
     * Called when the watchlist was loaded successfully.
     *
     * @param outputData the username and the movies in their watchlist
     */
    void prepareSuccessView(DisplayWatchlistOutputData outputData);

    /**
     * Called when the watchlist could not be loaded,
     * for example, when no user is logged in.
     *
     * @param errorMessage the explanation shown to the user
     */
    void prepareFailView(String errorMessage);
}
