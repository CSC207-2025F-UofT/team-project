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
    private LocalDate date;
    private boolean edited;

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
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public boolean isEdited() { 
        return this.edited; 
    }


}