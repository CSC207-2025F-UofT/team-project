package interface_adapter.AddToWatchlist;

import use_case.AddToWatchlist.AddToWatchlistInputBoundary;
import use_case.AddToWatchlist.AddToWatchlistInputData;

/**
 * Controller for the Add to Watchlist use case.
 * Called by the view when the "Add to Watchlist" button is clicked.
 */
public class AddToWatchlistController {
    private final AddToWatchlistInputBoundary interactor;

    public AddToWatchlistController(AddToWatchlistInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Adds the given movie to the user's watchlist.
     * @param username the logged-in user
     * @param movieId the id of the movie being viewed
     * @param movieTitle the title of the movie being viewed
     * @param posterUrl the full poster URL of the movie being viewed
     */
    public void execute(String username, String movieId, String movieTitle, String posterUrl) {
        interactor.execute(new AddToWatchlistInputData(username, movieId, movieTitle, posterUrl));
    }

    /**
     * Removes the given movie from the user's watchlist.
     * @param username the logged-in user
     * @param movieId the id of the movie to remove
     * @param movieTitle the title of the movie to remove
     * @param posterUrl the full poster URL of the movie to remove
     */
    public void remove(String username, String movieId, String movieTitle, String posterUrl) {
        interactor.remove(new AddToWatchlistInputData(username, movieId, movieTitle, posterUrl));
    }
}
