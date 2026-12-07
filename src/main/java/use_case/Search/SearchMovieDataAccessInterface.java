package use_case.Search;

import java.util.List;

/**
 * The DAO interface for the Search Use Case.
 */
public interface SearchMovieDataAccessInterface {

    /**
     * Asks for the corresponding get movie method.
     * @param movieTitle the movie title
     * @return return a list of strings with the relevant movie data
     */
    List<String[]> getMovie(String movieTitle);
}
