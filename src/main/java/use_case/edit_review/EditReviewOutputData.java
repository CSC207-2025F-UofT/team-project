package use_case.edit_review;

import java.time.LocalDate;

public class EditReviewOutputData {
    private final String usernameReviewer;
    private final int rating;
    private final String contents;
    private final LocalDate date;
    private final float averageRating;
    
    public EditReviewOutputData(String usernameReviewer, int rating, 
                               String contents, LocalDate date, 
                               float averageRating) {
        this.usernameReviewer = usernameReviewer;
        this.rating = rating;
        this.contents = contents;
        this.date = date;
        this.averageRating = averageRating;
    }
    
    public String getUsernameReviewer() { return this.usernameReviewer; }
    
    public int getRating() { return this.rating; }
    
    public String getContents() { return this.contents; }
    
    public LocalDate getDate() { return this.date; }
    
    public float getAverageRating() { return this.averageRating; }
}
