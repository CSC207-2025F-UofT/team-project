package entities;

import java.time.LocalDate;

/** 
 * A review left by a user for a tutor. 
 */
public class Review {
    private final User reviewer;
    private final Tutor tutor;
    private int rating;
    private String contents;
    private final LocalDate date;
    private boolean edited;

    /**
     * Creates a new, unedited review.
     *
     * @param reviewer the user leaving the review
     * @param tutor the tutor being reviewed
     * @param rating the rating (1 to 5)
     * @param contents the body of the review
     * @param date the date the review was created
     */
    public Review(User reviewer, Tutor tutor, int rating, String contents, 
                  LocalDate date) {
        this.reviewer = reviewer;
        this.tutor = tutor;
        this.rating = rating;
        this.contents = contents;
        this.date = date;
        this.edited = false;
    }

    public int getRating() {
        return this.rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
        this.edited = true;
    }

    public String getContents() {
        return this.contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
        this.edited = true;
    }
    
    public User getReviewer() { 
        return this.reviewer; 
    }
    
    public Tutor getTutor() { 
        return this.tutor; 
    }
    
    public LocalDate getDate() { 
        return this.date; 
    }
    
    public boolean isEdited() { 
        return this.edited; 
    }


}