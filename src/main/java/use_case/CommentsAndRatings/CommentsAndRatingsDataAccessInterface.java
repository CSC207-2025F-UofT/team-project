
package use_case.CommentsAndRatings;

import entities.FilmFeedback;

import java.util.List;
import java.io.IOException;

/**
 * Defines access to movie reviews for the CommentsAndRatings Use Case.
 */
public interface CommentsAndRatingsDataAccessInterface {

    /**
     * Retrieves reviews for the specified movie.
     *
     * @param movieId the TMDB ID of the selected movie
     * @return the reviews for the selected movie
     * @throws IOException if the reviews cannot be retrieved
     */
    List<FilmFeedback> getCommentsAndRatings(int movieId)
            throws IOException;
}
