package use_case.MovieDetail;

/**
 * Output boundary for the Movie Detail use case.
 * Defines the methods used by the interactor to pass success or failure
 * results to the presenter.
 */
public interface MovieDetailOutputBoundary {

    /**
     * Prepares the success view with the retrieved movie details.
     *
     * @param outputData the output data containing movie and similar movie info
     */
    void prepareSuccessView(MovieDetailOutputData outputData);

    /**
     * Prepares the failure view when movie details cannot be retrieved.
     *
     * @param errorMessage the message describing why the request failed
     */
    void prepareFailView(String errorMessage);
}