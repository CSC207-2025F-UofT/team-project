package use_case.MovieDetail;

/**
 * Input boundary for the Movie Detail use case.
 * Defines the entry point invoked by the controller to load movie details.
 */
public interface MovieDetailInputBoundary {

    /**
     * Executes the Movie Detail use case using the provided input data.
     *
     * @param movieDetailInputData the input data containing the target movie ID
     */
    void execute(MovieDetailInputData movieDetailInputData);
}
