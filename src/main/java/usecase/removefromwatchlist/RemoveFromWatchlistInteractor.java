package usecase.removefromwatchlist;

import entities.Stock;
import entities.Watchlist;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * The Remove From Watchlist Interactor.
 */
public class RemoveFromWatchlistInteractor implements RemoveFromWatchlistInputBoundary {
  private final RemoveFromWatchlistDataAccessInterface watchlistDataAccessObject;
  private final RemoveFromWatchlistOutputBoundary presenter;

  /**
   * Creates a new RemoveFromWatchlistInteractor.
   *
   * @param watchlistDataAccessInterface Data access object for the saved watchlist
   * @param outputBoundary The presenter
   */
  public RemoveFromWatchlistInteractor(
          RemoveFromWatchlistDataAccessInterface watchlistDataAccessInterface,
          RemoveFromWatchlistOutputBoundary outputBoundary) {
    this.watchlistDataAccessObject = watchlistDataAccessInterface;
    this.presenter = outputBoundary;
  }

  @Override
  public void execute(RemoveFromWatchlistInputData inputData) {
    String rawTicker = inputData.getTicker();
    if (rawTicker == null || rawTicker.isBlank()) {
      presenter.prepareFailView("Choose a stock from your watchlist to remove.");
      return;
    }
    Stock stock = new Stock(rawTicker.strip().toUpperCase(Locale.ROOT));
    String notRemoved = stock.getTicker()
            + " was not removed from your watchlist. Please try again.";

    // The stock is removed inside the DAO's update, so an addition running at the same time cannot
    // be undone by this save, nor this removal by the addition's save. If the stock is already
    // gone, nothing is saved, but the user still sees the up-to-date watchlist without it.
    Watchlist watchlist;
    try {
      watchlist = watchlistDataAccessObject.updateWatchlist(current -> current.removeStock(stock));
    } catch (IOException e) {
      // A failed save leaves the saved watchlist untouched, so nothing needs rolling back.
      presenter.prepareFailView(notRemoved);
      return;
    }

    List<String> tickers = watchlist.getStocks().stream()
            .map(Stock::getTicker)
            .collect(Collectors.toList());
    presenter.prepareSuccessView(new RemoveFromWatchlistOutputData(stock.getTicker(), tickers));
  }
}
