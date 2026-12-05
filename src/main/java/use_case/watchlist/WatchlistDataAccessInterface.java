package use_case.watchlist;

import entity.Review;
import java.util.List;

/**
 * Data access gateway interface for the watchlist use case.
 */
public interface WatchlistDataAccessInterface {
  /**
   * Persists a review entry in the watchlist.
   *
   * @param review the review to save
   */
  void saveReview(Review review);

  /**
   * Removes the review entry for the given movie ID.
   *
   * @param movieId the movie identifier
   */
  void removeReview(int movieId);

  /**
   * Retrieves the review entry for the given movie ID.
   *
   * @param movieId the movie identifier
   * @return the matching review, or {@code null} if not found
   */
  Review getReview(int movieId);

  /**
   * Retrieves all review entries currently stored in the watchlist.
   *
   * @return list of all reviews
   */
  List<Review> getAllReviews();

  /**
   * Checks whether a review exists for the given movie ID.
   *
   * @param movieId the movie identifier
   * @return {@code true} if an entry exists, {@code false} otherwise
   */
  boolean existsById(int movieId);
}
