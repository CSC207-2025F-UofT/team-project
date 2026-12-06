package use_case.leave_review;

/**
 * Holds the data entered by the user to leave a review, passed from the
 * controller to the interactor.
 */
public class LeaveReviewInputData {
    private final String usernameReviewer;
    private final String usernameTutor;
    private final int rating;
    private final String contents;

    /**
     * Creates the input data for the leave review use case.
     * 
     * @param usernameReviewer the username of the user leaving the review
     * @param usernameTutor the username of the tutor being reviewed
     * @param rating the rating chosen by the user (1 to 5)
     * @param contents the body of the new review
     */
    public LeaveReviewInputData(String usernameReviewer, String usernameTutor, int rating, String contents) {
        this.usernameReviewer = usernameReviewer;
        this.usernameTutor = usernameTutor;
        this.rating = rating;
        this.contents = contents;
    }
    
    public String getUsernameReviewer() { return this.usernameReviewer; }
    
    public String getUsernameTutor() { return this.usernameTutor; }
    
    public int getRating() { return this.rating; }
    
    public String getContents() { return this.contents; }


}
