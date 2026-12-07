package use_case.browse_closet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The output data for the browse closet use case.
 */
public class BrowseClosetOutputData {
  private final List<ClosetItemData> items;
  private final int totalCount;
  private final int topCount;
  private final int bottomCount;

  /**
   * Constructs a BrowseClosetOutputData.
   *
   * @param items the closet items to display
   * @param totalCount the total number of items
   * @param topCount the number of tops
   * @param bottomCount the number of bottoms
   */
  public BrowseClosetOutputData(List<ClosetItemData> items, int totalCount,
                                int topCount, int bottomCount) {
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
