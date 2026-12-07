package use_case.DisplayWatchlist;

import entities.WatchlistMovie;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactor for loading and displaying a user's watchlist.
 */
public final class DisplayWatchlistInteractor
        implements DisplayWatchlistInputBoundary {

    /** The data access object for loading the watchlist. */
    private final DisplayWatchlistDataAccessInterface dataAccess;

    /** The presenter for the Display Watchlist use case. */
    private final DisplayWatchlistOutputBoundary presenter;

    /**
     * Creates a display watchlist interactor.
     *
     * @param watchlistDataAccess the watchlist data access object
     * @param watchlistPresenter the watchlist presenter
     */
    public DisplayWatchlistInteractor(
            final DisplayWatchlistDataAccessInterface watchlistDataAccess,
            final DisplayWatchlistOutputBoundary watchlistPresenter) {
        this.dataAccess = watchlistDataAccess;
        this.presenter = watchlistPresenter;
    }

    @Override
    public void execute(final DisplayWatchlistInputData inputData) {
        final String username = inputData.getUsername();

        // Step 1: make sure we know which user's watchlist to load.
        if (username == null || username.isEmpty()) {
            presenter.prepareFailView("No user is logged in.");
            return;
        }

        // Step 2: ask the data access object for the saved watchlist.
        final List<WatchlistMovie> movies = dataAccess.getWatchlist(username);

        // Step 3: convert entities into output data.
        final List<DisplayWatchlistOutputData.MovieData> movieData =
                new ArrayList<>();

        for (WatchlistMovie movie : movies) {
            movieData.add(
                    new DisplayWatchlistOutputData.MovieData(
                            movie.getId(),
                            movie.getTitle(),
                            movie.getPosterUrl()
                    )
            );
        }

        // Step 4: pass the output data to the presenter.
        final DisplayWatchlistOutputData outputData =
                new DisplayWatchlistOutputData(username, movieData);

        presenter.prepareSuccessView(outputData);
    }
}
