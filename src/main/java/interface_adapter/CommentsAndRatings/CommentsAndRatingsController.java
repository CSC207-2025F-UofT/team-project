
package interface_adapter.CommentsAndRatings;

import use_case.CommentsAndRatings.CommentsAndRatingsInputBoundary;
import use_case.CommentsAndRatings.CommentsAndRatingsInputData;

/**
 * Converts a selected movie ID into a CommentsAndRatings Use Case request.
 */
public class CommentsAndRatingsController {

    /**
     * The input boundary for this use case.
     */
    private final CommentsAndRatingsInputBoundary reviewsInteractor;

    /**
     * Creates a CommentsAndRatingsController with the required dependencies.
     *
     * @param interactor the input boundary for this use case.
     */
    public CommentsAndRatingsController(
            final CommentsAndRatingsInputBoundary interactor) {
        this.reviewsInteractor = interactor;
    }

    /**
     * Executes the CommentsAndRatings Use Case.
     *
     * @param movieId the TMDB ID of the selected movie.
     */
    public void execute(final int movieId) {
        final CommentsAndRatingsInputData inputData =
                new CommentsAndRatingsInputData(movieId);
        reviewsInteractor.execute(inputData);
    }
}
