package use_case.Reviews;

import entities.MovieReview;
import java.util.List;
import java.io.IOException;

/**
 *  Retrieves movie reviews and reports success or retrieval errors
 */
public class ReviewsInteractor implements ReviewsInputBoundary{
    private final ReviewsDataAccessInterface reviewsDataAccessObject;
    private final ReviewsOutputBoundary reviewsPresenter;

    /**
     * Creates ReviewsInteractor with dependencies required for its operation
     *
     * @param reviewsDataAccessObject the review retrieval interface
     * @param reviewsPresenter the output boundary for the Reviews Use Case
     */
    public ReviewsInteractor(ReviewsDataAccessInterface reviewsDataAccessObject, ReviewsOutputBoundary reviewsPresenter){
        this.reviewsDataAccessObject = reviewsDataAccessObject;
        this.reviewsPresenter  = reviewsPresenter;
    }

    /**
     * Executes the Reviews Use Case
     * @param inputData the input data for the use case
     */
    @Override
    public void execute(ReviewsInputData inputData){
        int movieId = inputData.getMovieId();
        try {
            List<MovieReview> reviews = reviewsDataAccessObject.getReviews(movieId);
            reviewsPresenter.prepareSuccessView(new ReviewsOutputData(reviews));
        } catch (IOException e){
            reviewsPresenter.prepareFailView("Failed to retrieve reviews");
        }
    }
}
