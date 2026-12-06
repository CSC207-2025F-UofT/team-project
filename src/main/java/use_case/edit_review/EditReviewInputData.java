package use_case.edit_review;

/**
 * Holds the data entered by the user to edit a review, passed from the
 * controller to the interactor.
 */
public class EditReviewInputData {
    private final String usernameReviewer;
    private final String usernameTutor;
    private final int rating;
    private final String contents;
    
    /**
     * Creates the input data for the edit review use case.
     * 
     * @param usernameReviewer the username of the user editing their review
     * @param usernameTutor the username of the tutor being reviewed
     * @param rating the (potentially updated) rating chosen by the user
     *               (1 to 5)
     * @param contents the (potentially updated) body of the review
     */
    public EditReviewInputData(String usernameReviewer, String usernameTutor, 
                               int rating, String contents) {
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
