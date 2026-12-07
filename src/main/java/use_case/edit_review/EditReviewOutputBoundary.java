package use_case.edit_review;

/**
 * Allows EditReviewInteractor to send the results of the edit review use case
 * to the outer layers.
 */
public interface EditReviewOutputBoundary {
    
    /**
     * Informs the presenter that the user has successfully updated their 
     * review.
     * 
     * @param outputData the updated review saved to the tutor's profile 
     *                   (reviewer, rating, contents, date, averageRating)
     */
    void prepareSuccessView(EditReviewOutputData outputData);
    
    /**
     * Informs the presenter that the user's review was not updated.
     *
     * @param errorMessage the message displayed to the user when the edit
     *                     review use case fails
     */
    void prepareFailView(String errorMessage);
}
