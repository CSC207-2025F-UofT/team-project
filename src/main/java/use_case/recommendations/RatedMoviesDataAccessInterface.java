package use_case.recommendations;

import entity.Review;
import java.util.List;

/** Gives the recommendations use case the movies the user has rated. */
public interface RatedMoviesDataAccessInterface {

  /**
   * Returns every saved review.
   *
   * @return the user's reviews
   */
  List<Review> getAllReviews();
}
