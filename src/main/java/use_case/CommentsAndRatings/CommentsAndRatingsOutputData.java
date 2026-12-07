
package use_case.CommentsAndRatings;

import java.util.ArrayList;
import java.util.List;

/**
 * Carries review data from the use case to the presenter
 * without exposing entities.
 */
public class CommentsAndRatingsOutputData {

    /**
     * The review entries prepared by the interactor.
     */
    private final List<CommentEntry> comments;

    /**
     * Creates output data from basic review fields.
     *
     * @param reviewEntries review entries prepared by the interactor
     */
    public CommentsAndRatingsOutputData(
            final List<CommentEntry> reviewEntries) {
        this.comments = new ArrayList<>(reviewEntries);
    }

    /**
     * Returns the review entries.
     *
     * @return review data for presentation
     */
    public List<CommentEntry> getCommentsAndRatings() {
        return comments;
    }

    /**
     * Plain data for one review, independent of the entity class.
     */
    public static class CommentEntry {

        /**
         * The name of the reviewer.
         */
        private final String author;

        /**
         * The text of the review.
         */
        private final String content;

        /**
         * The optional reviewer rating.
         */
        private final Double rating;

        /**
         * Creates an output entry.
         *
         * @param reviewerName name of the reviewer
         * @param reviewContent text of the review
         * @param reviewRating optional reviewer rating
         */
        public CommentEntry(final String reviewerName,
                            final String reviewContent,
                            final Double reviewRating) {
            this.author = reviewerName;
            this.content = reviewContent;
            this.rating = reviewRating;
        }

        /**
         * Returns the name of the reviewer.
         *
         * @return the reviewer name
         */
        public String getAuthor() {
            return author;
        }

        /**
         * Returns the text of the review.
         *
         * @return the review content
         */
        public String getContent() {
            return content;
        }

        /**
         * Returns the optional reviewer rating.
         *
         * @return the rating, or null if no rating is available
         */
        public Double getRating() {
            return rating;
        }
    }
}
