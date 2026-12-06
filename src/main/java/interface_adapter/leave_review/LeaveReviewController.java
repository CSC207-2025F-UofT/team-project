package interface_adapter.leave_review;

import use_case.leave_review.LeaveReviewInputBoundary;
import use_case.leave_review.LeaveReviewInputData;

public class LeaveReviewController {
    private final LeaveReviewInputBoundary leaveReviewInputBoundary;
    
    public LeaveReviewController(LeaveReviewInputBoundary leaveReviewInputBoundary) {
        this.leaveReviewInputBoundary = leaveReviewInputBoundary;
    }
    
    /**
     * Execute the leave review use case.
     * Package the view's values into InputData.
     */
    public void execute(String usernameReviewer, String usernameTutor, int rating, String contents) {
        final LeaveReviewInputData inputData = new LeaveReviewInputData(
                usernameReviewer,
                usernameTutor,
                rating,
                contents);
        leaveReviewInputBoundary.execute(inputData);
    }
}
