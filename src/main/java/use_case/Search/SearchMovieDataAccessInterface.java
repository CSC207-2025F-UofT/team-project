package use_case.Search;

import entities.Movie;
import java.util.List;

/**
 * The DAO interface for the Search Use Case.
 */
public interface SearchMovieDataAccessInterface {

    /**
     * Asks for the corresponding get movie method.
     * @param movieTitle the movie title
     */
    List<String[]> getMovie(String movieTitle);
}