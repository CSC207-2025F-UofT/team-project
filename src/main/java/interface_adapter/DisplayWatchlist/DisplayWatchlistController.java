package interface_adapter.DisplayWatchlist;

import use_case.DisplayWatchlist.DisplayWatchlistInputBoundary;
import use_case.DisplayWatchlist.DisplayWatchlistInputData;

/**
 * Controller for the Display Watchlist use case.
 * Called by the view whenever the watchlist page needs to reload its data,
 * for example, when the page is opened or after a movie was added.
 */
public final class DisplayWatchlistController {

    /** The interactor for displaying the watchlist. */
    private final DisplayWatchlistInputBoundary interactor;

    /**
     * Creates a display watchlist controller.
     *
     * @param watchlistInteractor the display watchlist interactor
     */
    public DisplayWatchlistController(
            final DisplayWatchlistInputBoundary watchlistInteractor) {
        this.interactor = watchlistInteractor;
    }

    /**
     * Loads the watchlist belonging to the given user.
     *
     * @param username the logged-in user
     */
    public void execute(final String username) {
        interactor.execute(new DisplayWatchlistInputData(username));
    }
}
