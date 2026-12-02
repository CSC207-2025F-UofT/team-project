package use_case.CommentsAndRatings;

import java.util.ArrayList;
import java.util.List;

/**
 * Carries review data from the use case to the presenter without exposing entities
 */
public class CommentsAndRatingsOutputData {
    private final List<CommentEntry> comments;

    /**
     * Creates output data from basic review fields
     *
     * @param comments review entries prepared by the interactor
     */
    public CommentsAndRatingsOutputData(List<CommentEntry> comments) {
        this.comments = new ArrayList<>(comments);
    }

    /**
     * Returns the review entries
     *
     * @return review data for presentation
     */
    public List<CommentEntry> getCommentsAndRatings() {
        return comments;
    }

    /**
     * Plain data for one review, independent of the entity class
     */
    public static class CommentEntry {
        private final String author;
        private final String content;
        private final Double rating;

        /**
         * Creates an output entry
         *
         * @param author name of the reviewer
         * @param content text of the review
         * @param rating optional reviewer rating
         */
        public CommentEntry(String author, String content, Double rating) {
            this.author = author;
            this.content = content;
            this.rating = rating;
        }

        public String getAuthor() {
            return author;
        }

        public String getContent() {
            return content;
        }

        public Double getRating() {
            return rating;
        }
    }
}
