package interface_adapter.ManageWatchlist;

import use_case.ManageWatchlist.ManageWatchlistOutputBoundary;
import use_case.ManageWatchlist.ManageWatchlistOutputData;

/**
 * Presenter for the Manage Watchlist use case.
 * Updates the ManageWatchlistViewModel with a confirmation or error message.
 */
public class ManageWatchlistPresenter implements ManageWatchlistOutputBoundary {
    private final ManageWatchlistViewModel addToWatchlistViewModel;

    public ManageWatchlistPresenter(ManageWatchlistViewModel addToWatchlistViewModel) {
        this.addToWatchlistViewModel = addToWatchlistViewModel;
    }

    @Override
    public void prepareSuccessView(ManageWatchlistOutputData outputData) {
        final ManageWatchlistState state = addToWatchlistViewModel.getState();
        state.setSuccess(true);
        state.setMessage(outputData.getMessage());
        addToWatchlistViewModel.setState(state);
        addToWatchlistViewModel.fireStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ManageWatchlistState state = addToWatchlistViewModel.getState();
        state.setSuccess(false);
        state.setMessage(errorMessage);
        addToWatchlistViewModel.setState(state);
        addToWatchlistViewModel.fireStateChanged();
    }
}
