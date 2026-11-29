package interface_adapter.Reviews;

import user_case.Reviews.ReviewsInputBoundary;
import user_case.Reviews.ReviewsInputData;

/**
 * Converts a selected movie ID into a Reviews Use Case request
 */
public class ReviewsController {
    private final ReviewsInputBoundary reviewsInteractor;

    /**
     * Creates a ReviewsController with the dependencies required for its operation
     *
     * @param reviewsInteractor
     */
    public ReviewsController(ReviewsInputBoundary reviewsInteractor){
        this.reviewsInteractor = reviewsInteractor;
    }

    /**
     * Executes the Reviews Use Case
     *
     * @param movieId the TMDB ID of the selected movie
     */
    public void execute(int movieId){
        ReviewsInputData inputData = new ReviewsInputData(movieId);
        reviewsInteractor.execute(inputData);
    }
}
