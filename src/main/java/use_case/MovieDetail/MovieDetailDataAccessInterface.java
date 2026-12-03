package use_case.MovieDetail;

import java.util.List;

import entities.Movie;

/**
 * Data access interface for the Movie Detail use case.
 * Defines methods for retrieving movie details, similar movies, and streaming
 * URLs from the data source.
 */
public interface MovieDetailDataAccessInterface {

    /**
     * Retrieves the movie entity matching the given ID.
     *
     * @param movieID the unique identifier of the movie
     * @return the matching {@link Movie}, or {@code null} if not found
     */
    Movie getMovieById(int movieID);

    /**
     * Retrieves a list of movies similar to the specified movie.
     *
     * @param movieID the unique identifier of the reference movie
     * @return a list of similar {@link Movie} objects
     */
    List<Movie> getSimilarMovies(int movieID);

    /**
     * Retrieves the Netflix URL associated with the specified movie.
     *
     * @param movieID the unique identifier of the movie
     * @return the Netflix URL string, or {@code null} if unavailable
     */
    String getNetflixUrl(int movieID);
}