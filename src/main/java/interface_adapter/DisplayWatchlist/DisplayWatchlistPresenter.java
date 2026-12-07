package interface_adapter.DisplayWatchlist;

import use_case.DisplayWatchlist.DisplayWatchlistOutputBoundary;
import use_case.DisplayWatchlist.DisplayWatchlistOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Presenter for the Display Watchlist use case.
 * Turns the loaded movies into a WatchlistState the view can render.
 */
public final class DisplayWatchlistPresenter
        implements DisplayWatchlistOutputBoundary {

    /** The view model for displaying the watchlist. */
    private final DisplayWatchlistViewModel displayWatchlistViewModel;

    /**
     * Creates a display watchlist presenter.
     *
     * @param viewModel the display watchlist view model
     */
    public DisplayWatchlistPresenter(
            final DisplayWatchlistViewModel viewModel) {
        this.displayWatchlistViewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            final DisplayWatchlistOutputData outputData) {
        final List<WatchlistState.Item> items = new ArrayList<>();

        for (DisplayWatchlistOutputData.MovieData movie
                : outputData.getMovies()) {
            items.add(new WatchlistState.Item(
                    movie.getId(),
                    movie.getTitle(),
                    movie.getPosterUrl()));
        }

        final WatchlistState state = displayWatchlistViewModel.getState();
        state.setUsername(outputData.getUsername());
        state.setItems(items);
        state.setErrorMessage("");
        displayWatchlistViewModel.setState(state);
        displayWatchlistViewModel.fireStateChanged();
    }

    @Override
    public void prepareFailView(final String errorMessage) {
        final WatchlistState state = displayWatchlistViewModel.getState();
        state.setErrorMessage(errorMessage);
        displayWatchlistViewModel.setState(state);
        displayWatchlistViewModel.fireStateChanged();
    }
}
