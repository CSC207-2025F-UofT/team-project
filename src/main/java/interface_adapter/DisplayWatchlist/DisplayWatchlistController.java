package interface_adapter.DisplayWatchlist;

import use_case.DisplayWatchlist.DisplayWatchlistInputBoundary;
import use_case.DisplayWatchlist.DisplayWatchlistInputData;

/**
 * Controller for the Display Watchlist use case.
 * Called by the view whenever the watchlist page needs to (re)load its data,
 * e.g. when the page is opened, or right after a movie was added.
 */
public class DisplayWatchlistController {
    private final DisplayWatchlistInputBoundary interactor;

    public DisplayWatchlistController(DisplayWatchlistInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Loads the watchlist belonging to the given user.
     * @param username the logged-in user
     */
    public void execute(String username) {
        interactor.execute(new DisplayWatchlistInputData(username));
    }
}
