package interfaceadapter.removefromwatchlist;

import usecase.removefromwatchlist.RemoveFromWatchlistInputBoundary;
import usecase.removefromwatchlist.RemoveFromWatchlistInputData;

/**
 * The controller for the Remove From Watchlist Use Case.
 */
public class RemoveFromWatchlistController {
  private final RemoveFromWatchlistInputBoundary interactor;

  /**
   * Creates a controller for the Remove From Watchlist Use Case.
   *
   * @param interactor The input boundary used to remove stocks
   */
  public RemoveFromWatchlistController(RemoveFromWatchlistInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Removes the chosen stock from the watchlist.
   *
   * @param ticker The ticker symbol of the stock to remove
   */
  public void execute(String ticker) {
    interactor.execute(new RemoveFromWatchlistInputData(ticker));
  }
}
