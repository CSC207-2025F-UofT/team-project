package interface_adapter.Reviews;

import use_case.Reviews.ReviewsOutputBoundary;
import use_case.Reviews.ReviewsOutputData;
import entities.MovieReview;

import java.util.ArrayList;
import java.util.List;

/**
 * Formats the results of the Reviews Use Case and updates the reviews view model
 */
public class ReviewsPresenter implements ReviewsOutputBoundary {
    private final ReviewsViewModel viewModel;

    /**
     * Creates a presenter that updates the supplied reviews view model
     *
     * @param viewModel the view model that receives formatted reviews and errors
     */
    public ReviewsPresenter(ReviewsViewModel viewModel){
        this.viewModel = viewModel;
    }

    /**
     * Formats the retrieved reviews and notifies listeners of the updated state
     * Reviews without a rating are displayed as "No rating"
     *
     * @param outputData the retrieved movie reviews
     */
    @Override
    public void prepareSuccessView(ReviewsOutputData outputData){
        List<String> formattedReviews = new ArrayList<>();
        for(MovieReview review : outputData.getReviews()){
            String ratingText;
            if(review.getRating() == null) {
                ratingText = "No rating";
            } else {
                ratingText = review.getRating().toString();
            }

            String formattedReview = review.getAuthor() + " (" + ratingText + ")\n" + review.getContent();
            formattedReviews.add(formattedReview);
        }
        ReviewsState state = new ReviewsState();
        state.setReviews(formattedReviews);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    /**
     * Updates the view model with a review retrieval error and notifies its listeners
     *
     * @param errorMessage the message to display when review retrieval fails
     */
    @Override
    public void prepareFailView(String errorMessage) {
        ReviewsState state = new ReviewsState();
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
