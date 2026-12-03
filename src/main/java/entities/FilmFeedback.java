package entities;

/**
 * Represents a movie review with an author, content, and optional rating
 */
public class FilmFeedback {
    private final String author;
    private final String content;
    private final Double rating;

    /**
     * Creates a new movie review
     *
     * @param author the name of the reviewer
     * @param content the review comment
     * @param rating the individual reviewer rating, or null if no rating exists.
     */
    public FilmFeedback(String author, String content, Double rating){
        this.author = author;
        this.content = content;
        this.rating = rating;
    }

    /**
     * Returns the author of this movie review
     *
     * @return the reviewer name
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Returns the text of this movie review
     *
     * @return the review text
     */
    public String getContent() {
        return content;
    }

    /**
     * Returns the optional numeric rating for this review
     *
     * @return the numeric rating, or null when the review has no rating
     */
    public Double getRating() {
        return rating;
    }
}

