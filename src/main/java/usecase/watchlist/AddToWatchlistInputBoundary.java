package usecase.watchlist;

/** Adds a stock to the logged-in user's watchlist. */
public interface AddToWatchlistInputBoundary {

  /**
   * Adds the stock, unless it is already on the list or the list is full. The outcome goes
   * to the {@link WatchlistOutputBoundary}.
   *
   * @param inputData the stock to add
   */
  void execute(WatchlistInputData inputData);
}
