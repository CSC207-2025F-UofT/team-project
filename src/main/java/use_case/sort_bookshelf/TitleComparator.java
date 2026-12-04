package use_case.sort_bookshelf;

import entity.Book;
import java.util.Comparator;

/**
 * Orders books alphabetically by title, ignoring case.
 * Books with no title come last.
 */
public class TitleComparator implements Comparator<Book> {
    private static final Comparator<String> NULLS_LAST =
            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);

    @Override
    public int compare(Book book1, Book book2) {
        return NULLS_LAST.compare(book1.getTitle(), book2.getTitle());
    }
}