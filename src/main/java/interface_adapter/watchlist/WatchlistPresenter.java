package interface_adapter.watchlist;

import interface_adapter.ViewManagerModel;
import java.util.ArrayList;
import java.util.List;
import use_case.watchlist.WatchlistOutputBoundary;
import use_case.watchlist.WatchlistOutputData;

/**
 * Presenter that translates watchlist output data into updates on {@link WatchlistViewModel}.
 */
public class WatchlistPresenter implements WatchlistOutputBoundary {
  private final ViewManagerModel viewManagerModel;
  private final WatchlistViewModel watchlistViewModel;

  /**
   * Creates a watchlist presenter.
   *
   * @param viewManagerModel the application view manager model
   * @param watchlistViewModel the watchlist view model to update
   */
  public WatchlistPresenter(ViewManagerModel viewManagerModel,
      WatchlistViewModel watchlistViewModel) {
    this.viewManagerModel = viewManagerModel;
    this.watchlistViewModel = watchlistViewModel;
  }

  @Override
  public void prepareSuccessView(WatchlistOutputData outputData) {
    final WatchlistState state = watchlistViewModel.getState();
    final List<WatchlistEntryState> entries = new ArrayList<>();
    for (WatchlistOutputData.Entry entry : outputData.getEntries()) {
      entries.add(new WatchlistEntryState(entry));
    }
    state.setEntries(entries);
    state.setSuccessMessage(outputData.getMessage());
    state.setErrorMessage("");
    watchlistViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String error) {
    final WatchlistState state = watchlistViewModel.getState();
    state.setErrorMessage(error);
    state.setSuccessMessage("");
    watchlistViewModel.notifyStateChanged();
  }
}
