package interface_adapter.watchlist;

import use_case.watchlist.WatchlistInputBoundary;

/**
 * Controller for forwarding user watchlist actions to the watchlist use case interactor.
 */
public class WatchlistController {
  private final WatchlistInputBoundary watchlistInteractor;

  /**
   * Creates a watchlist controller backed by the given input boundary.
   *
   * @param watchlistInteractor the watchlist use case input boundary
   */
  public WatchlistController(WatchlistInputBoundary watchlistInteractor) {
    this.watchlistInteractor = watchlistInteractor;
  }

  /**
   * Requests that the watchlist entries be loaded.
   */
  public void loadWatchlist() {
    watchlistInteractor.loadWatchlist();
  }

  /**
   * Requests an update to an existing review in the watchlist.
   *
   * @param movieId the movie identifier
   * @param newRating the updated rating
   * @param newReviewText the updated review text
   * @param newDateWatched the updated watch date in YYYY-MM-DD format
   */
  public void updateReview(int movieId, double newRating, String newReviewText,
      String newDateWatched) {
    watchlistInteractor.updateReview(movieId, newRating, newReviewText, newDateWatched);
  }

  /**
   * Requests removal of a movie review from the watchlist.
   *
   * @param movieId the movie identifier
   */
  public void deleteReview(int movieId) {
    watchlistInteractor.deleteReview(movieId);
  }
}
