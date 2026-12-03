package uses.browse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BrowseOutputData {
    private final List<ProductSummary> items;
    private final boolean hasMore;

    private final boolean firstBlock;

    public BrowseOutputData(List<ProductSummary> items, boolean hasMore) {
        this(items, hasMore, false);
    }

    public BrowseOutputData(List<ProductSummary> items, boolean hasMore, boolean firstBlock) {
        this.firstBlock = firstBlock;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.hasMore = hasMore;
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
}
