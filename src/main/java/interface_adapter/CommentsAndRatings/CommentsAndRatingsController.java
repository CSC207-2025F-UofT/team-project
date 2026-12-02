package interface_adapter.CommentsAndRatings;

import use_case.CommentsAndRatings.CommentsAndRatingsInputBoundary;
import use_case.CommentsAndRatings.CommentsAndRatingsInputData;

/**
 * Converts a selected movie ID into a CommentsAndRatings Use Case request
 */
public class CommentsAndRatingsController {
    private final CommentsAndRatingsInputBoundary reviewsInteractor;

    /**
     * Creates a CommentsAndRatingsController with the dependencies required for its operation
     *
     * @param reviewsInteractor
     */
    public CommentsAndRatingsController(CommentsAndRatingsInputBoundary reviewsInteractor){
        this.reviewsInteractor = reviewsInteractor;
    }

    /**
     * Executes the CommentsAndRatings Use Case
     *
     * @param movieId the TMDB ID of the selected movie
     */
    public void execute(int movieId){
        CommentsAndRatingsInputData inputData = new CommentsAndRatingsInputData(movieId);
        reviewsInteractor.execute(inputData);
    }
}
