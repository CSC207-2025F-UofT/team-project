package use_case.sort_bookshelf;

import entity.Book;
import java.util.Comparator;

/**
 * Orders books by their review rating.
 * Books with no review, or a review with no rating, always come last,
 * in either direction. Books with the same rating are ordered by title.
 */
public class RatingComparator implements Comparator<Book> {

    private final TitleComparator titleComparator = new TitleComparator();
    private final boolean highestFirst;

    /**
     * Creates a rating comparator.
     * @param highestFirst true to put the highest rating first,
     *                     false to put the lowest rating first
     */
    public RatingComparator(boolean highestFirst) {
        this.highestFirst = highestFirst;
    }

    @Override
    public int compare(Book book1, Book book2) {
        final Integer rating1 = ratingOf(book1);
        final Integer rating2 = ratingOf(book2);

        // Put all unrated books after rated books
        if (rating1 == null && rating2 == null) {
            return titleComparator.compare(book1, book2);
        }
        else if (rating1 == null) {
            return 1;
        }
        else if (rating2 == null) {
            return -1;
        }

        int ratingOrder;
        if (highestFirst) {
            ratingOrder = Integer.compare(rating2, rating1);
        } else {
            ratingOrder = Integer.compare(rating1, rating2);
        }

        // Ties broken by title
        if (ratingOrder != 0) {
            return ratingOrder;
        }
        return titleComparator.compare(book1, book2);
    }

    /**
     * Returns the book's rating.
     * @param book the book
     * @return the rating, or null if the book has no review or the review has no rating
     */
    private static Integer ratingOf(Book book) {
        if (book.getReview() == null) {
            return null;
        }
        return book.getReview().getRating();
    }
}