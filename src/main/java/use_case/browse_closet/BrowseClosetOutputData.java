package use_case.browse_closet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * TODO: RIE
 */

public class BrowseClosetOutputData {
    private final List<ClosetItemData> items;
    private final int totalCount;
    private final int topCount;
    private final int bottomCount;

    public BrowseClosetOutputData(List<ClosetItemData> items, int totalCount, int topCount, int bottomCount) {
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.totalCount = totalCount;
        this.topCount = topCount;
        this.bottomCount = bottomCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getTopCount() {
        return topCount;
    }

    public int getBottomCount() {
        return bottomCount;
    }

    public List<ClosetItemData> getItems() {
        return items;
    }
}