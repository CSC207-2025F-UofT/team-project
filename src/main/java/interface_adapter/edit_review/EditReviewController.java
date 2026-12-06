package interface_adapter.edit_review;

import use_case.edit_review.EditReviewInputBoundary;
import use_case.edit_review.EditReviewInputData;

/**
 * Controller for the edit review use case.
 * Receives the user's input from the view and passes it to the interactor.
 */
public class EditReviewController {
    private final EditReviewInputBoundary editReviewInputBoundary;
    
    /**
     * Creates a controller for the edit review use case.
     * 
     * @param editReviewInputBoundary the interactor that edits the review
     */
    public EditReviewController(EditReviewInputBoundary editReviewInputBoundary) {
        this.editReviewInputBoundary = editReviewInputBoundary;
    }
    
    /**
     * Executes the edit review use case.
     * Packages the view's values into InputData.
     * 
     * @param usernameReviewer the input username of the person reviewing
     * @param usernameTutor the input username of the person being reviewed
     * @param rating the chosen rating, between 1 and 5 included
     * @param contents the body of the review
     */
    public void execute(String usernameReviewer, String usernameTutor,
                        int rating, String contents) {
        final EditReviewInputData inputData = new EditReviewInputData(
                usernameReviewer,
                usernameTutor,
                rating,
                contents);
        editReviewInputBoundary.execute(inputData);
    }
}
