package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Collection of {@link Review} entries tracked in the user's watchlist.
 */
public class Watchlist {
  private final List<Review> reviews;

  /**
   * Creates an empty watchlist.
   */
  public Watchlist() {
    reviews = new ArrayList<>();
  }

  /**
   * Adds a review to the watchlist, replacing any existing entry with the same movie ID.
   *
   * @param review the review to add or update
   */
  public void addReview(Review review) {
    for (int i = 0; i < reviews.size(); i++) {
      if (reviews.get(i).getMovie().getMovieID() == review.getMovie().getMovieID()) {
        reviews.set(i, review);
        return;
      }
    }
    reviews.add(review);
  }

  /**
   * Removes the entry matching the given review's movie, if present.
   *
   * @param review the review to remove
   */
  public void removeReview(Review review) {
    if (review != null) {
      removeReview(review.getMovie().getMovieID());
    }
  }

  /**
   * Removes the review for the specified movie ID, if present.
   *
   * @param movieId the ID of the movie to remove
   */
  public void removeReview(int movieId) {
    reviews.removeIf(r -> r.getMovie().getMovieID() == movieId);
  }

  /**
   * Finds the review associated with the given movie.
   *
   * @param movie the movie to look up
   * @return the matching review, or {@code null} if not found
   */
  public Review getReview(Movie movie) {
    if (movie == null) {
      return null;
    }
    return getReview(movie.getMovieID());
  }

  /**
   * Finds the review associated with the given movie ID.
   *
   * @param movieId the ID of the movie to look up
   * @return the matching review, or {@code null} if not found
   */
  public Review getReview(int movieId) {
    for (Review review : reviews) {
      if (review.getMovie().getMovieID() == movieId) {
        return review;
      }
    }
    return null;
  }

  public List<Review> getReviews() {
    return Collections.unmodifiableList(reviews);
  }
}
