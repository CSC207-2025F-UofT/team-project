package interface_adapter.ManageWatchlist;

import use_case.ManageWatchlist.ManageWatchlistInputBoundary;
import use_case.ManageWatchlist.ManageWatchlistInputData;

/**
 * Controller for the Manage Watchlist use case.
 * Called by the views when the "Add to Watchlist" or "Remove" button is clicked.
 */
public class ManageWatchlistController {
    private final ManageWatchlistInputBoundary interactor;

    public ManageWatchlistController(ManageWatchlistInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Adds the given movie to the user's watchlist.
     * @param username the logged-in user
     * @param movieId the id of the movie being viewed
     * @param movieTitle the title of the movie being viewed
     * @param posterUrl the full poster URL of the movie being viewed
     */
    public void add(String username, String movieId, String movieTitle, String posterUrl) {
        interactor.add(new ManageWatchlistInputData(username, movieId, movieTitle, posterUrl));
    }

    /**
     * Removes the given movie from the user's watchlist.
     * @param username the logged-in user
     * @param movieId the id of the movie to remove
     * @param movieTitle the title of the movie to remove
     * @param posterUrl the full poster URL of the movie to remove
     */
    public void remove(String username, String movieId, String movieTitle, String posterUrl) {
        interactor.remove(new ManageWatchlistInputData(username, movieId, movieTitle, posterUrl));
    }
}
