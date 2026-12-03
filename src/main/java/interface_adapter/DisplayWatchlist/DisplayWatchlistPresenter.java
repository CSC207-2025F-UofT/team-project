package interface_adapter.DisplayWatchlist;

import use_case.DisplayWatchlist.DisplayWatchlistOutputBoundary;
import use_case.DisplayWatchlist.DisplayWatchlistOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Presenter for the Display Watchlist use case.
 * Turns the loaded movies into a WatchlistState the view can render.
 */
public class DisplayWatchlistPresenter implements DisplayWatchlistOutputBoundary {
    private final DisplayWatchlistViewModel displayWatchlistViewModel;

    public DisplayWatchlistPresenter(DisplayWatchlistViewModel displayWatchlistViewModel) {
        this.displayWatchlistViewModel = displayWatchlistViewModel;
    }

    @Override
    public void prepareSuccessView(DisplayWatchlistOutputData outputData) {
        final List<WatchlistState.Item> items = new ArrayList<>();
        for (DisplayWatchlistOutputData.MovieData movie
                : outputData.getMovies()) {
            items.add(new WatchlistState.Item(movie.getId(), movie.getTitle(), movie.getPosterUrl()));
        }

        final WatchlistState state = displayWatchlistViewModel.getState();
        state.setUsername(outputData.getUsername());
        state.setItems(items);
        state.setErrorMessage("");
        displayWatchlistViewModel.setState(state);
        displayWatchlistViewModel.fireStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final WatchlistState state = displayWatchlistViewModel.getState();
        state.setErrorMessage(errorMessage);
        displayWatchlistViewModel.setState(state);
        displayWatchlistViewModel.fireStateChanged();
    }
}
