package use_case.movie_detail;

import entity.Movie;
import entity.Review;

import java.io.IOException;

public interface MovieDetailDataAccessInterface {
    /** Returns the movie with its credits, or null if the movie was not found. */
    Movie getMovieDetails(int movieId) throws IOException;

    /** Returns the user's saved review, or null if there is none. */
    Review getReview(int movieId);
}
