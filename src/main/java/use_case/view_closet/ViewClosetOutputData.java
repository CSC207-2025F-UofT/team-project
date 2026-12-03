package use_case.view_closet;

import entity.ClothingItem;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * TODO: RIE
 */

public class ViewClosetOutputData {
    private final List<ClothingItem> items;
    private final int totalCount;
    private final int topCount;
    private final int bottomCount;

    public ViewClosetOutputData(List<ClothingItem> items, int totalCount, int topCount, int bottomCount) {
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

    public List<ClothingItem> getItems() {
        return items;
    }
}