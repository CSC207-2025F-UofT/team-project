package use_case.ManageWatchlist;

import entities.WatchlistMovie;
import entities.WatchlistMovieFactory;

/**
 * Interactor for adding and removing movies from the user's watchlist.
 */
public final class ManageWatchlistInteractor
        implements ManageWatchlistInputBoundary {

    /** The data access object for managing the watchlist. */
    private final ManageWatchlistDataAccessInterface dataAccess;

    /** The presenter for the Manage Watchlist use case. */
    private final ManageWatchlistOutputBoundary presenter;

    /** The factory for creating watchlist movies. */
    private final WatchlistMovieFactory movieFactory;

    /**
     * Creates a manage watchlist interactor.
     *
     * @param watchlistDataAccess the watchlist data access object
     * @param watchlistPresenter the watchlist presenter
     * @param factory the watchlist movie factory
     */
    public ManageWatchlistInteractor(
            final ManageWatchlistDataAccessInterface watchlistDataAccess,
            final ManageWatchlistOutputBoundary watchlistPresenter,
            final WatchlistMovieFactory factory) {
        this.dataAccess = watchlistDataAccess;
        this.presenter = watchlistPresenter;
        this.movieFactory = factory;
    }

    @Override
    public void add(final ManageWatchlistInputData inputData) {
        final String username = inputData.getUsername();
        final String movieId = inputData.getMovieId();
        final String movieTitle = inputData.getMovieTitle();
        final String posterUrl = inputData.getPosterUrl();

        // Step 2: check that the movie is not already in the watchlist.
        if (dataAccess.isInWatchlist(username, movieId)) {
            presenter.prepareFailView(
                    movieTitle + " is already in your watchlist.");
            return;
        }

        // Step 3: add the movie to the watchlist and save it.
        final WatchlistMovie movie =
                movieFactory.create(movieId, movieTitle, posterUrl);
        dataAccess.addToWatchlist(username, movie);

        // Step 4: show a confirmation message.
        final ManageWatchlistOutputData outputData =
                new ManageWatchlistOutputData(
                        movieId,
                        movieTitle,
                        posterUrl,
                        movieTitle + " was added to your watchlist.");
        presenter.prepareSuccessView(outputData);
    }

    @Override
    public void remove(final ManageWatchlistInputData inputData) {
        final String username = inputData.getUsername();
        final String movieId = inputData.getMovieId();
        final String movieTitle = inputData.getMovieTitle();
        final String posterUrl = inputData.getPosterUrl();

        // The movie must be in the watchlist to be removed.
        if (!dataAccess.isInWatchlist(username, movieId)) {
            presenter.prepareFailView(
                    movieTitle + " is not in your watchlist.");
            return;
        }

        dataAccess.removeFromWatchlist(username, movieId);

        final ManageWatchlistOutputData outputData =
                new ManageWatchlistOutputData(
                        movieId,
                        movieTitle,
                        posterUrl,
                        movieTitle + " was removed from your watchlist.");
        presenter.prepareSuccessView(outputData);
    }
}
