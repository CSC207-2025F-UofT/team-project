package interfaceadapter.watchlist;

import java.util.List;
import java.util.Objects;
import usecase.watchlist.WatchlistItem;
import usecase.watchlist.WatchlistOutputBoundary;
import usecase.watchlist.WatchlistOutputData;

/** Turns the watchlist use cases' outcomes into what the screens show. */
public class WatchlistPresenter implements WatchlistOutputBoundary {

  private final WatchlistViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the watchlist's view model
   * @throws NullPointerException if {@code viewModel} is null
   */
  public WatchlistPresenter(WatchlistViewModel viewModel) {
    this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
  }

  /**
   * Shows the list with its prices. A load keeps the last add or remove message, so a price
   * refresh doesn't hide it.
   *
   * @param outputData the list and what changed
   */
  @Override
  public void prepareSuccessView(WatchlistOutputData outputData) {
    List<WatchlistState.Row> rows = outputData.items().stream().map(this::row).toList();
    String message = outputData.message() != null
        ? outputData.message() : viewModel.getState().message();
    viewModel.setState(new WatchlistState(rows, message, null));
  }

  /**
   * Keeps the list as it is and shows the error.
   *
   * @param error why the request failed
   */
  @Override
  public void prepareFailView(String error) {
    viewModel.setState(new WatchlistState(viewModel.getState().rows(), null, error));
  }

  private WatchlistState.Row row(WatchlistItem item) {
    if (!item.hasPrice()) {
      return new WatchlistState.Row(item.ticker(), false, 0, 0, 0);
    }
    return new WatchlistState.Row(item.ticker(), true, item.price().toCents(),
        item.change().toCents(), item.changePercent().doubleValue());
  }
}
