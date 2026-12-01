package uses.browse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BrowseOutputData {
    private final List<ProductSummary> items;
    private final boolean hasMore;

    public BrowseOutputData(List<ProductSummary> items, boolean hasMore) {
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.hasMore = hasMore;
    }

    public List<ProductSummary> getItems() {
        return items;
    }

    public boolean hasMore() {
        return hasMore;
    }
}
