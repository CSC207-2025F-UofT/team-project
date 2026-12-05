package use_case.watchlist;

/**
 * Input boundary for watchlist operations.
 */
public interface WatchlistInputBoundary {
  /**
   * Loads all entries in the user's watchlist.
   */
  void loadWatchlist();

  /**
   * Updates an existing watchlist review entry.
   *
   * @param movieId the movie identifier
   * @param newRating the updated rating between 0.0 and 5.0
   * @param newReviewText the updated review text
   * @param newDateWatched the updated watch date in YYYY-MM-DD format, or empty to clear
   */
  void updateReview(int movieId, double newRating, String newReviewText, String newDateWatched);

  /**
   * Deletes the review entry for the specified movie.
   *
   * @param movieId the movie identifier
   */
  void deleteReview(int movieId);
}
