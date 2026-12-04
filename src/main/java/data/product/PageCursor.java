package data.product;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

/**
 * Walks through the pages of one running query, skipping empty pages.
 *
 * <p>It keeps the query's page iterator open between blocks instead of restarting the query
 * from a continuation token. That matters for vector searches: the Cosmos Java SDK sorts
 * {@code ORDER BY VectorDistance} results on the client and returns their pages without
 * continuation tokens, so restarting from a token would stop after the first page.
 *
 * @param <P> the page type, such as a Cosmos {@code FeedResponse}
 * @param <T> the item type
 */
final class PageCursor<P, T> {
    private final Iterator<P> pages;
    private final Function<P, List<T>> results;

    /**
     * @param pages the query's pages, read lazily
     * @param results gets the items on a page
     */
    PageCursor(Iterator<P> pages, Function<P, List<T>> results) {
        this.pages = pages;
        this.results = results;
    }

    /**
     * Returns the next page that has items. Cross-partition queries can return empty pages
     * with more results after them, so those are skipped.
     * @return the items, or an empty list when the query has no more
     */
    List<T> nextPage() {
        while (pages.hasNext()) {
            List<T> items = results.apply(pages.next());
            if (items != null && !items.isEmpty()) {
                return items;
            }
        }
        return Collections.emptyList();
    }

    /**
     * Whether the query may have more pages. It can be true when only empty pages remain;
     * the next call to {@link #nextPage()} then returns an empty list.
     * @return true if more pages may follow
     */
    boolean hasMore() {
        return pages.hasNext();
    }
}
