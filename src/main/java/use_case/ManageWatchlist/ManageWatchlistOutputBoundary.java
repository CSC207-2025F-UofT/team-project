package use_case.ManageWatchlist;

/**
 * Output boundary for the Manage Watchlist use case.
 */
public interface ManageWatchlistOutputBoundary {

    /**
     * Called when a movie is successfully added to or removed
     * from the watchlist.
     *
     * @param outputData the movie and a confirmation message
     */
    void prepareSuccessView(ManageWatchlistOutputData outputData);

    /**
     * Called when a movie could not be added to or removed
     * from the watchlist.
     *
     * @param errorMessage the explanation shown to the user
     */
    void prepareFailView(String errorMessage);
}
