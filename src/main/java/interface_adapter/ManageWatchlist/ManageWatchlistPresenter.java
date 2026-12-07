package interface_adapter.ManageWatchlist;

import use_case.ManageWatchlist.ManageWatchlistOutputBoundary;
import use_case.ManageWatchlist.ManageWatchlistOutputData;

/**
 * Presenter for the Manage Watchlist use case.
 * Updates the ManageWatchlistViewModel with a confirmation or error message.
 */
public final class ManageWatchlistPresenter
        implements ManageWatchlistOutputBoundary {

    /** The view model for managing the watchlist. */
    private final ManageWatchlistViewModel addToWatchlistViewModel;

    /**
     * Creates a manage watchlist presenter.
     *
     * @param viewModel the manage watchlist view model
     */
    public ManageWatchlistPresenter(
            final ManageWatchlistViewModel viewModel) {
        this.addToWatchlistViewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            final ManageWatchlistOutputData outputData) {
        final ManageWatchlistState state = addToWatchlistViewModel.getState();
        state.setSuccess(true);
        state.setMessage(outputData.getMessage());
        addToWatchlistViewModel.setState(state);
        addToWatchlistViewModel.fireStateChanged();
    }

    @Override
    public void prepareFailView(final String errorMessage) {
        final ManageWatchlistState state = addToWatchlistViewModel.getState();
        state.setSuccess(false);
        state.setMessage(errorMessage);
        addToWatchlistViewModel.setState(state);
        addToWatchlistViewModel.fireStateChanged();
    }
}
