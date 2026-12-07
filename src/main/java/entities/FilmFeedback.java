
package entities;

/**
 * Represents a movie review with an author, content, and optional rating.
 */
public class FilmFeedback {

    /**
     * The name of the reviewer.
     */
    private final String author;

    /**
     * The text of the movie review.
     */
    private final String content;

    /**
     * The optional numeric rating of the review.
     */
    private final Double rating;

    /**
     * Creates a new movie review.
     *
     * @param reviewerName the name of the reviewer
     * @param reviewContent the review comment
     * @param reviewRating the reviewer rating, or null if none exists
     */
    public FilmFeedback(final String reviewerName,
                        final String reviewContent,
                        final Double reviewRating) {
        this.author = reviewerName;
        this.content = reviewContent;
        this.rating = reviewRating;
    }

    /**
     * Returns the author of this movie review.
     *
     * @return the reviewer name
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Returns the text of this movie review.
     *
     * @return the review text
     */
    public String getContent() {
        return content;
    }

    /**
     * Returns the optional numeric rating for this review.
     *
     * @return the numeric rating, or null when the review has no rating
     */
    public Double getRating() {
        return rating;
    }
}
