package interface_adapter.edit_review;

import use_case.edit_review.EditReviewInputBoundary;
import use_case.edit_review.EditReviewInputData;

public class EditReviewController {
    private final EditReviewInputBoundary editReviewInputBoundary;
    
    public EditReviewController(EditReviewInputBoundary editReviewInputBoundary) {
        this.editReviewInputBoundary = editReviewInputBoundary;
    }
    
    /**
     * Execute the edit review use case.
     * Package the view's values into InputData.
     */
    public void execute(String usernameReviewer, String usernameTutor, int rating, String contents) {
        final EditReviewInputData inputData = new EditReviewInputData(
                usernameReviewer,
                usernameTutor,
                rating,
                contents);
        editReviewInputBoundary.execute(inputData);
    }
}
