package use_case.edit_review;

import java.time.LocalDate;

/**
 * Holds the results of the edit review use case, passed from the
 * interactor to the presenter.
 */
public class EditReviewOutputData {
    private final String usernameReviewer;
    private final int rating;
    private final String contents;
    private final LocalDate date;
    private final float averageRating;
    private final boolean edited;
    
    /**
     * Creates the output data for the edit review use case.
     * 
     * @param usernameReviewer the username of the user editing the review
     * @param rating the (potentially updated) rating chosen by the user 
     *               (1 to 5)
     * @param contents the (potentially updated) body of the review
     * @param date the date the review was originally created
     * @param averageRating the new average rating of the tutor
     * @param edited whether the review has been edited
     */
    public EditReviewOutputData(String usernameReviewer, int rating, 
                               String contents, LocalDate date, 
                               float averageRating, boolean edited) {
        this.usernameReviewer = usernameReviewer;
        this.rating = rating;
        this.contents = contents;
        this.date = date;
        this.averageRating = averageRating;
        this.edited = edited;
    }
    
    public String getUsernameReviewer() { return this.usernameReviewer; }
    
    public int getRating() { return this.rating; }
    
    public String getContents() { return this.contents; }
    
    public LocalDate getDate() { return this.date; }
    
    public float getAverageRating() { return this.averageRating; }
    
    public boolean isEdited() { return this.edited; }
}
