package adapters.browse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BrowseState {
    private final List<ProductCard> cards;
    private final boolean hasMore;
    private final String error;
    private final boolean loadedOnce;
    private final int searchId;

    public BrowseState() {
        this(Collections.emptyList(), true, "", false, 0);
    }

    public BrowseState(List<ProductCard> cards, boolean hasMore, String error, boolean loadedOnce,
                       int searchId) {
        this.searchId = searchId;
        this.cards = Collections.unmodifiableList(new ArrayList<>(cards));
        this.hasMore = hasMore;
        this.error = error;
        this.loadedOnce = loadedOnce;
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

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int getLoadedCount() {
        return cards.size();
    }
}
