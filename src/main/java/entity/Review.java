package entity;

/** 
 * A review left by a user for a tutor. 
 */
public class Review {
    private final User reviewer;
    private final Tutor tutor;
    private int rating;
    private String contents;

    public Review(User reviewer, Tutor tutor, int rating, String contents) {
        this.reviewer = reviewer;
        this.tutor = tutor;
        this.rating = rating;
        this.contents = contents;
    }

    public int getRating() {
        return this.rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getContents() {
        return this.contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }
    
    public User getReviewer() { return this.reviewer; }
    
    public Tutor getTutor() { return this.tutor; }


}