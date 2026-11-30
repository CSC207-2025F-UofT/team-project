package usecase.removefromwatchlist;

/**
 * The Remove From Watchlist Use Case.
 */
public interface RemoveFromWatchlistInputBoundary {
  /**
   * Removes a stock from the watchlist.
   *
   * @param inputData The stock to remove
   */
  void execute(RemoveFromWatchlistInputData inputData);
}
