package use_case.MovieDetail;

/**
 * Input data for the Movie Detail use case.
 * Encapsulates the target movie ID passed to the interactor.
 */
public class MovieDetailInputData {

    private final int movieID;

    /**
     * Constructs a MovieDetailInputData instance for the given movie ID.
     *
     * @param movieID the unique identifier of the movie to retrieve
     */
    public MovieDetailInputData(int movieID) {
        this.movieID = movieID;
    }

    /**
     * Returns the movie ID.
     *
     * @return the unique identifier of the movie
     */
    public int getMovieID() {
        return movieID;
    }
}