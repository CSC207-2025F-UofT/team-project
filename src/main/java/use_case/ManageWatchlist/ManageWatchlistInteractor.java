package use_case.ManageWatchlist;

import entities.WatchlistMovie;
import entities.WatchlistMovieFactory;

public class ManageWatchlistInteractor implements ManageWatchlistInputBoundary {
    private final ManageWatchlistDataAccessInterface dataAccess;
    private final ManageWatchlistOutputBoundary presenter;
    private final WatchlistMovieFactory movieFactory;

    public ManageWatchlistInteractor(ManageWatchlistDataAccessInterface dataAccess,
                                    ManageWatchlistOutputBoundary presenter, WatchlistMovieFactory movieFactory){
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.movieFactory = movieFactory;
    }

    @Override
    public void add(ManageWatchlistInputData inputData) {
        final String username = inputData.getUsername();
        final String movieId = inputData.getMovieId();
        final String movieTitle = inputData.getMovieTitle();
        final String posterUrl = inputData.getPosterUrl();


        // Step 2: check that the movie is not already in the watchlist (extension 2a)
        if (dataAccess.isInWatchlist(username, movieId)) {
            presenter.prepareFailView(movieTitle + " is already in your watchlist.");
            return;
        }

        // Step 3: add the movie to the watchlist and save it
        final WatchlistMovie movie = movieFactory.create(movieId, movieTitle, posterUrl);
        dataAccess.addToWatchlist(username, movie);

        // Step 4: show a confirmation message
        final ManageWatchlistOutputData outputData = new ManageWatchlistOutputData(
                movieId, movieTitle, posterUrl, movieTitle + " was added to your watchlist.");
        presenter.prepareSuccessView(outputData);
    }

    @Override
    public void remove(ManageWatchlistInputData inputData) {
        final String username = inputData.getUsername();
        final String movieId = inputData.getMovieId();
        final String movieTitle = inputData.getMovieTitle();
        final String posterUrl = inputData.getPosterUrl();

        // The movie must be in the watchlist to be removed
        if (!dataAccess.isInWatchlist(username, movieId)) {
            presenter.prepareFailView(movieTitle + " is not in your watchlist.");
            return;
        }

        dataAccess.removeFromWatchlist(username, movieId);

        final ManageWatchlistOutputData outputData = new ManageWatchlistOutputData(
                movieId, movieTitle, posterUrl, movieTitle + " was removed from your watchlist.");
        presenter.prepareSuccessView(outputData);
    }
}
