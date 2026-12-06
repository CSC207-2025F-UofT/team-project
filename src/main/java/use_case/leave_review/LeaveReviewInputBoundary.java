package use_case.leave_review;

/**
 * Allows LeaveReviewController to execute the leave review use case.
 */
public interface LeaveReviewInputBoundary {

    /**
     * Executes the leave review use case once the user has passed its data.
     * 
     * @param inputData the review entered by the user (reviewer, tutor,
     *                  rating, contents)
     */
    void execute(LeaveReviewInputData inputData);
    
}
