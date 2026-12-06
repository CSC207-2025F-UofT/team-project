package usecase.watchlist;

/** Removes a stock from the logged-in user's watchlist. */
public interface RemoveFromWatchlistInputBoundary {

  /**
   * Removes the stock. The outcome goes to the {@link WatchlistOutputBoundary}.
   *
   * @param inputData the stock to remove
   */
  void execute(WatchlistInputData inputData);
}
