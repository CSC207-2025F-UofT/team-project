package use_case.Detail;

/**
 * Input data for the Movie Detail use case.
 * Encapsulates the target movie ID passed to the interactor.
 */
public class DetailInputData {

    /** The unique identifier of the movie to retrieve. */
    private final int movieID;

    /**
     * Constructs a DetailInputData instance for the given movie ID.
     *
     * @param inputMovieID the unique identifier of the movie to retrieve
     */
    public DetailInputData(final int inputMovieID) {
        this.movieID = inputMovieID;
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
