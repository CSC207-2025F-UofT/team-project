package use_case.watchlist;

/**
 * Output boundary for presenting watchlist use case results.
 */
public interface WatchlistOutputBoundary {
  /**
   * Prepares the view for a successful watchlist operation.
   *
   * @param outputData the updated watchlist entries and status message
   */
  void prepareSuccessView(WatchlistOutputData outputData);

  /**
   * Prepares the view when a watchlist operation fails.
   *
   * @param error the error message to display
   */
  void prepareFailView(String error);
}
