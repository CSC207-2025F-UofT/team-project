package use_case.Reviews;

import entities.MovieReview;
import java.util.List;
import java.io.IOException;

/**
 * interface for retrieving movie reviews
 */

public interface ReviewsDataAccessInterface {
    List<MovieReview> getReviews(int movieId)
        throws IOException;
}
