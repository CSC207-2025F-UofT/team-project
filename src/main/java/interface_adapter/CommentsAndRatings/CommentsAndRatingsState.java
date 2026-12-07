
package interface_adapter.CommentsAndRatings;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores formatted movie reviews and an optional error message.
 */
public class CommentsAndRatingsState {

    /**
     * The formatted movie reviews.
     */
    private List<String> reviews = new ArrayList<>();

    /**
     * The error message for review retrieval.
     */
    private String errorMessage = "";

    /**
     * Retrieves the formatted movie reviews.
     *
     * @return the formatted review texts currently stored in the state
     */
    public List<String> getCommentsAndRatings() {
        return reviews;
    }

    /**
     * Updates the formatted reviews in the current state.
     *
     * @param formattedReviews the formatted review texts to display
     */
    public void setCommentsAndRatings(
            final List<String> formattedReviews) {
        this.reviews = new ArrayList<>(formattedReviews);
    }

    /**
     * Returns the current CommentsAndRatings error message.
     *
     * @return the error message, or an empty string when there is no error
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Updates the error message displayed for reviews.
     *
     * @param message the message describing the failure
     */
    public void setErrorMessage(final String message) {
        this.errorMessage = message;
    }
}
