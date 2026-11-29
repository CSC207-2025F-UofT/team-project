package use_case.sort_bookshelf;

import entity.Book;
import java.util.Comparator;

/**
 * Orders books alphabetically by author, ignoring case.
 * Books with no author come last. Books by the same author are ordered by title.
 */
public class AuthorComparator implements Comparator<Book> {
    private static final Comparator<String> NULLS_LAST =
            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);

    private final TitleComparator titleComparator = new TitleComparator();

    @Override
    public int compare(Book book1, Book book2) {
        int order = NULLS_LAST.compare(book1.getAuthor(), book2.getAuthor());
        // Use title as tiebreaker
        if (order == 0) {
            return titleComparator.compare(book1, book2);
        }
        return order;
    }
}