package usecase.removefromwatchlist;

/**
 * The output boundary for the Remove From Watchlist Use Case.
 */
public interface RemoveFromWatchlistOutputBoundary {
  /**
   * Prepares the view showing the updated watchlist after a stock was removed.
   *
   * @param outputData The removed ticker and the updated watchlist
   */
  void prepareSuccessView(RemoveFromWatchlistOutputData outputData);

  /**
   * Prepares the view when a stock could not be removed. The watchlist is unchanged.
   *
   * @param errorMessage Explanation of the failure
   */
  void prepareFailView(String errorMessage);
}
