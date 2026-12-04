package interfaceadapter.removefromwatchlist;

import usecase.removefromwatchlist.RemoveFromWatchlistOutputBoundary;
import usecase.removefromwatchlist.RemoveFromWatchlistOutputData;

/**
 * The Presenter for the Remove From Watchlist Use Case.
 */
public class RemoveFromWatchlistPresenter implements RemoveFromWatchlistOutputBoundary {
  private final RemoveFromWatchlistViewModel viewModel;

  /**
   * Creates a presenter for removal results.
   *
   * @param viewModel The view model to update
   */
  public RemoveFromWatchlistPresenter(RemoveFromWatchlistViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public synchronized void prepareSuccessView(RemoveFromWatchlistOutputData outputData) {
    viewModel.setState(new RemoveFromWatchlistState(outputData.getRemovedTicker(),
            outputData.getWatchlistTickers(),
            outputData.getRemovedTicker() + " was removed from your watchlist.", false));
    viewModel.firePropertyChange(RemoveFromWatchlistViewModel.REMOVE_PROPERTY);
  }

  @Override
  public synchronized void prepareFailView(String errorMessage) {
    viewModel.setState(new RemoveFromWatchlistState(null, null, errorMessage, true));
    viewModel.firePropertyChange(RemoveFromWatchlistViewModel.REMOVE_PROPERTY);
  }
}
