package use_case.leave_review;

import java.time.LocalDate;

/**
 * Holds the results of the leave review use case, passed from the
 * interactor to the presenter.
 */
public class LeaveReviewOutputData {
    private final String usernameReviewer;
    private final int rating;
    private final String contents;
    private final LocalDate date;
    private final float averageRating;

    /**
     * Creates the output data for the leave review use case.
     * 
     * @param usernameReviewer the username of the user leaving the review
     * @param rating the rating chosen by the user (1 to 5)
     * @param contents the body of the new review
     * @param date the date the review was created (today)
     * @param averageRating the new average rating of the tutor
     */
    public LeaveReviewOutputData(String usernameReviewer, int rating,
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
