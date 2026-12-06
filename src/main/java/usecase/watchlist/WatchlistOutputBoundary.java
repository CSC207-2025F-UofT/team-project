package usecase.watchlist;

/**
 * Receives the outcome of adding, removing or listing. Exactly one method is called for each
 * use case call.
 */
public interface WatchlistOutputBoundary {

  /**
   * Called with the watchlist as it now is.
   *
   * @param outputData the stocks with their prices, and what changed
   */
  void prepareSuccessView(WatchlistOutputData outputData);

  /**
   * Called when nothing could be done; the watchlist didn't change.
   *
   * @param error a message ready to show to the user
   */
  void prepareFailView(String error);
}
