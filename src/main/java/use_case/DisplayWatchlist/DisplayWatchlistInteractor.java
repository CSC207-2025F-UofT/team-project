package use_case.DisplayWatchlist;

import entities.WatchlistMovie;

import java.util.ArrayList;
import java.util.List;

public class DisplayWatchlistInteractor implements DisplayWatchlistInputBoundary {
    private final DisplayWatchlistDataAccessInterface dataAccess;
    private final DisplayWatchlistOutputBoundary presenter;

    public DisplayWatchlistInteractor(DisplayWatchlistDataAccessInterface dataAccess,
                                    DisplayWatchlistOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(DisplayWatchlistInputData inputData) {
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
