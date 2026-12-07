package interface_adapter.ManageWatchlist;

import use_case.ManageWatchlist.ManageWatchlistInputBoundary;
import use_case.ManageWatchlist.ManageWatchlistInputData;

/**
 * Controller for the Manage Watchlist use case.
 * Called by the views when the "Add to Watchlist"
 * or "Remove" button is clicked.
 */
public final class ManageWatchlistController {

    /** The interactor for managing the watchlist. */
    private final ManageWatchlistInputBoundary interactor;

    /**
     * Creates a manage watchlist controller.
     *
     * @param watchlistInteractor the manage watchlist interactor
     */
    public ManageWatchlistController(
            final ManageWatchlistInputBoundary watchlistInteractor) {
        this.interactor = watchlistInteractor;
    }

    /**
     * Adds the given movie to the user's watchlist.
     *
     * @param username the logged-in user
     * @param movieId the id of the movie being viewed
     * @param movieTitle the title of the movie being viewed
     * @param posterUrl the full poster URL of the movie being viewed
     */
    public void add(final String username,
                    final String movieId,
                    final String movieTitle,
                    final String posterUrl) {
        interactor.add(new ManageWatchlistInputData(
                username, movieId, movieTitle, posterUrl));
    }

    /**
     * Removes the given movie from the user's watchlist.
     *
     * @param username the logged-in user
     * @param movieId the id of the movie to remove
     * @param movieTitle the title of the movie to remove
     * @param posterUrl the full poster URL of the movie to remove
     */
    public void remove(final String username,
                       final String movieId,
                       final String movieTitle,
                       final String posterUrl) {
        interactor.remove(new ManageWatchlistInputData(
                username, movieId, movieTitle, posterUrl));
    }
}
