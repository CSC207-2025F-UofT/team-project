package use_case.sort_bookshelf;

import entity.Book;
import java.time.LocalDateTime;
import java.util.Comparator;

/**
 * Orders books by the date they were added to the bookshelf.
 * Books with no date added come last in either direction.
 * Books added at the same time are ordered by title.
 */
public class DateAddedComparator implements Comparator<Book> {

    private final TitleComparator titleComparator = new TitleComparator();
    private final Comparator<LocalDateTime> dateOrder;

    /**
     * Creates a date added comparator.
     * @param mostRecentFirst true to put the most recently added book first,
     *                        false to put the oldest first
     */
    public DateAddedComparator(boolean mostRecentFirst) {
        final Comparator<LocalDateTime> order = mostRecentFirst
                ? Comparator.<LocalDateTime>reverseOrder()
                : Comparator.<LocalDateTime>naturalOrder();
        this.dateOrder = Comparator.nullsLast(order);
    }

    @Override
    public int compare(Book book1, Book book2) {
        int result = dateOrder.compare(book1.getDateAdded(), book2.getDateAdded());

        // Ties broken by title
        if (result != 0) {
            return result;
        }
        return titleComparator.compare(book1, book2);
    }
}