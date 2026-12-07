package interface_adapter.leave_review;

import use_case.leave_review.LeaveReviewInputBoundary;
import use_case.leave_review.LeaveReviewInputData;

/**
 * Controller for the leave review use case.
 * Receives the user's input from the view and passes it to the interactor.
 */
public class LeaveReviewController {
    private final LeaveReviewInputBoundary leaveReviewInputBoundary;
    
    /**
     * Creates a controller for the leave review use case.
     * 
     * @param leaveReviewInputBoundary the interactor that creates the review
     */
    public LeaveReviewController(LeaveReviewInputBoundary leaveReviewInputBoundary) {
        this.leaveReviewInputBoundary = leaveReviewInputBoundary;
    }
    
    /**
     * Executes the leave review use case.
     * Packages the view's values into InputData.
     * 
     * @param usernameReviewer the input username of the person reviewing
     * @param usernameTutor the input username of the person being reviewed
     * @param rating the chosen rating, between 1 and 5 included
     * @param contents the body of the review
     */
    public void execute(String usernameReviewer, String usernameTutor,
                        int rating, String contents) {
        final LeaveReviewInputData inputData = new LeaveReviewInputData(
                usernameReviewer,
                usernameTutor,
                rating,
                contents);
        leaveReviewInputBoundary.execute(inputData);
    }
}
