package adapters.browse;

import uses.browse.SearchKind;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable view state for the browse page: the product cards shown, whether more can be loaded,
 * and any error or notice.
 */
public final class BrowseState {
    private final List<ProductCard> cards;
    private final boolean hasMore;
    private final String error;
    private final boolean loadedOnce;
    private final int searchId;
    private final SearchKind searchKind;
    private final String notice;

    public BrowseState() {
        this(Collections.emptyList(), true, "", false, 0);
    }

    public BrowseState(List<ProductCard> cards, boolean hasMore, String error, boolean loadedOnce,
                       int searchId) {
        this(cards, hasMore, error, loadedOnce, searchId, SearchKind.ALL, "");
    }

    public BrowseState(List<ProductCard> cards, boolean hasMore, String error, boolean loadedOnce,
                       int searchId, SearchKind searchKind, String notice) {
        this.searchId = searchId;
        this.cards = Collections.unmodifiableList(new ArrayList<>(cards));
        this.hasMore = hasMore;
        this.error = error;
        this.loadedOnce = loadedOnce;
        this.searchKind = searchKind == null ? SearchKind.ALL : searchKind;
        this.notice = notice == null ? "" : notice;
    }

    public List<ProductCard> getCards() {
        return cards;
    }

    public boolean hasMore() {
        return hasMore;
    }

    public String getError() {
        return error;
    }

    public boolean isLoadedOnce() {
        return loadedOnce;
    }

    /** Changes whenever the cards are replaced by a new search rather than appended to. */
    public int getSearchId() {
        return searchId;
    }

    /** The kind of the current search, kept so that later blocks are described the same way. */
    SearchKind getSearchKind() {
        return searchKind;
    }

    /**
     * A message to show after the cards, such as that there are no results or no more
     * results; empty when there is nothing to say.
     */
    public String getNotice() {
        return notice;
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }
}
