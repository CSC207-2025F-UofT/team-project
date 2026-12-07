package use_case.leave_review;

/**
 * Allows LeaveReviewInteractor to send the results of the leave review use case
 * to the outer layers.
 */
public interface LeaveReviewOutputBoundary {

    /**
     * Informs the presenter that the user has successfully left a review.
     * 
     * @param outputData the review saved to the tutor's profile (reviewer,
     *                   rating, contents, date, averageRating)
     */
    void prepareSuccessView(LeaveReviewOutputData outputData);
    
    /**
     * Informs the presenter that the user's review was not saved.
     *
     * @param errorMessage the message that will be displayed to the user when
     *                     the leave review use case fails
     */
    void prepareFailView(String errorMessage);
}
