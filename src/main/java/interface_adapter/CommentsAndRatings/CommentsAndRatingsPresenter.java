
package interface_adapter.CommentsAndRatings;

import use_case.CommentsAndRatings.CommentsAndRatingsOutputBoundary;
import use_case.CommentsAndRatings.CommentsAndRatingsOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Formats the results of the CommentsAndRatings Use Case
 * and updates the reviews view model.
 */
public class CommentsAndRatingsPresenter
        implements CommentsAndRatingsOutputBoundary {

    /**
     * The view model that receives formatted reviews and errors.
     */
    private final CommentsAndRatingsViewModel viewModel;

    /**
     * Creates a presenter that updates the supplied reviews view model.
     *
     * @param model the view model that receives formatted reviews and errors
     */
    public CommentsAndRatingsPresenter(
            final CommentsAndRatingsViewModel model) {
        this.viewModel = model;
    }

    /**
     * Formats the retrieved reviews and notifies listeners
     * of the updated state.
     * CommentsAndRatings without a rating are displayed as "No rating".
     *
     * @param outputData the retrieved movie reviews
     */
    @Override
    public void prepareSuccessView(
            final CommentsAndRatingsOutputData outputData) {
        List<String> formattedCommentsAndRatings = new ArrayList<>();

        for (CommentsAndRatingsOutputData.CommentEntry review
                : outputData.getCommentsAndRatings()) {
            String ratingText;
            if (review.getRating() == null) {
                ratingText = "No rating";
            } else {
                ratingText = review.getRating().toString();
            }

            String formattedReview = review.getAuthor()
                    + " (" + ratingText + ")\n"
                    + review.getContent();
            formattedCommentsAndRatings.add(formattedReview);
        }

        CommentsAndRatingsState state = new CommentsAndRatingsState();
        state.setCommentsAndRatings(formattedCommentsAndRatings);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    /**
     * Updates the view model with a review retrieval error
     * and notifies its listeners.
     *
     * @param errorMessage the message to display when review retrieval fails
     */
    @Override
    public void prepareFailView(final String errorMessage) {
        CommentsAndRatingsState state = new CommentsAndRatingsState();
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
