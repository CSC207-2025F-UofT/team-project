package uses.browse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The result of a successful run of the browse use case, which loads products a block at a time
 * using the user's search and filters.
 */
public final class BrowseOutputData {
    private final List<ProductSummary> items;
    private final boolean hasMore;
    private final boolean firstBlock;
    private final SearchKind searchKind;

    public BrowseOutputData(List<ProductSummary> items, boolean hasMore) {
        this(items, hasMore, false);
    }

    public BrowseOutputData(List<ProductSummary> items, boolean hasMore, boolean firstBlock) {
        this(items, hasMore, firstBlock, SearchKind.ALL);
    }

    public BrowseOutputData(List<ProductSummary> items, boolean hasMore, boolean firstBlock,
                            SearchKind searchKind) {
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.hasMore = hasMore;
        this.firstBlock = firstBlock;
        this.searchKind = searchKind == null ? SearchKind.ALL : searchKind;
    }

    public List<ProductSummary> getItems() {
        return items;
    }

    /** True if these items start a new search and replace any earlier ones. */
    public boolean isFirstBlock() {
        return firstBlock;
    }

    public boolean hasMore() {
        return hasMore;
    }

    /**
     * The kind of search that started these results. Only set on the first block; later
     * blocks continue the same search, so the presenter keeps the kind it was first given.
     */
    public SearchKind getSearchKind() {
        return searchKind;
    }
}
