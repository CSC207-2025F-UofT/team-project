package interface_adapter.CommentsAndRatings;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores formatted movie reviews and an optional error message
 */
public class CommentsAndRatingsState {
    private List<String> reviews = new ArrayList<>();
    private String errorMessage = "";

    /**
     * Retrieves reviews for the specified reviews
     *
     * @return the formatted review texts currently stored in the state
     */
    public List<String> getCommentsAndRatings() {
        return reviews;
    }

    /**
     * Updates the formatted reviews in the current state
     *
     * @param reviews the formatted reviews text to display
     */
    public void setCommentsAndRatings(List<String> reviews) {
        this.reviews = new ArrayList<>(reviews);
    }

    /**
     * Returns the current CommentsAndRatings error message
     *
     * @return the error message, or an empty string when there is no error
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Updates the error message displayed for reviews
     * @param errorMessage the message describing the failure
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}

