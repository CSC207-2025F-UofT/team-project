package interface_adapter.leave_review;

/**
 * State of the leave review panel: the tutor being reviewed, the review just
 * submitted (rating, contents), the tutor's average rating, and the error
 * message if the review was not saved (null otherwise).
 */
public class LeaveReviewState {
    private int rating;
    private String contents;
    private String usernameTutor;
    private float averageRating;
    private String errorMessage = null;
    
    public void setRating(int rating) {
        this.rating = rating;
    }
    
    public void setContents(String contents) {
        this.contents = contents;
    }
    
    public void setUsernameTutor(String usernameTutor) {
        this.usernameTutor = usernameTutor;
    }
    
    public void setAverageRating(float averageRating) {
        this.averageRating = averageRating;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage= errorMessage;
    }
    
    public int getRating() {
        return this.rating;
    }
    
    public String getContents() {
        return this.contents;
    }
    
    public String getUsernameTutor() {
        return this.usernameTutor;
    }
    
    public float getAverageRating() {
        return this.averageRating;
    }
    
    public String getErrorMessage() {
        return this.errorMessage;
    }
}
