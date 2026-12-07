package use_case.edit_review;

/**
 * Allows EditReviewController to execute the edit review use case.
 */
public interface EditReviewInputBoundary {
    
    /**
     * Executes the edit review use case once the user has passed its data.
     * 
     * @param inputData the updated review entered by the user (reviewer, tutor,
     *                  rating, contents)
     */
    void execute(EditReviewInputData inputData);
    
}
