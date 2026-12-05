package interface_adapter.view_closet;

import java.util.List;

// state stores items that the closet should display
// starting with an empty list
public class ViewClosetState {
    private List<ClosetItemViewData> items = List.of();
    public List<ClosetItemViewData> getItems() {
        return items;
    }

    private int totalCount;
    private int topCount;
    private int bottomCount;

    public void setItems(List<ClosetItemViewData> items) {
        this.items = items;
    }

    public void setCounts(int totalCount, int topCount, int bottomCount) {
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
}
