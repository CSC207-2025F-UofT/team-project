package use_case.Reviews;

import entities.MovieReview;
import java.util.List;
import java.io.IOException;

/**
 * Defines access to movie reviews for the Reviews Use Case
 */
public interface ReviewsDataAccessInterface {

    /**
     * Retrieves reviews for the specified movie
     *
     * @param movieId the TMDB ID of the selected movie
     * @return the reviews for the selected movie
     * @throws IOException if the reviews can't be retrieved
     */
    List<MovieReview> getReviews(int movieId)
        throws IOException;
}
