package interface_adapter.edit_review;

import java.time.LocalDate;

/**
 * State of the edit review panel: the user's review as currently displayed
 * (rating, contents, reviewer, original date, whether it was edited),
 * the tutor's average rating, and the error message if the last edit failed
 * (null otherwise).
 */
public class EditReviewState {
    private int rating;
    private String contents;
    private String usernameReviewer;
    private float averageRating;
    private String errorMessage = null;
    private LocalDate date;
    private boolean edited;
    
    public void setRating(int rating) {
        this.rating = rating;
    }
    
    public void setContents(String contents) {
        this.contents = contents;
    }
    
    public void setUsernameReviewer(String usernameReviewer) {
        this.usernameReviewer = usernameReviewer;
    }
    
    public void setAverageRating(float averageRating) {
        this.averageRating = averageRating;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage= errorMessage;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public void setEdited(boolean edited) {
        this.edited = edited;
    }
    
    public int getRating() {
        return this.rating;
    }
    
    public String getContents() {
        return this.contents;
    }

    public String getUsernameReviewer() {
        return usernameReviewer;
    }
    
    public float getAverageRating() {
        return this.averageRating;
    }
    
    public String getErrorMessage() {
        return this.errorMessage;
    }
    
    public LocalDate getDate() {
        return this.date;
    }
    
    public boolean isEdited() {
        return this.edited;
    }
}
