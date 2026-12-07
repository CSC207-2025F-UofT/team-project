package interface_adapter.browse_closet;

import java.util.List;

/**
 * The state for the browse closet view.
 * Store the items that the closet should display, starting with an empty list.
 */

public class BrowseClosetState {
  private List<ClosetItemDisplayData> items = List.of();

  private int totalCount;
  private int topCount;
  private int bottomCount;

  /**
   * Returns the closet items to display.
   *
   * @return the closet items
   */
  public List<ClosetItemDisplayData> getItems() {
    return items;
  }

  /**
   * Sets the closet items to display.
   *
   * @param items the closet items to display.
   */
  public void setItems(List<ClosetItemDisplayData> items) {
    this.items = items;
  }

  /**
   * Sets the item counts shown in the closet summary.
   *
   * @param totalCount the total number of items
   * @param topCount the number of tops
   * @param bottomCount the number of bottoms
   */
  public void setCounts(int totalCount, int topCount, int bottomCount) {
    this.totalCount = totalCount;
    this.topCount = topCount;
    this.bottomCount = bottomCount;
  }

  /**
   * Returns the total number of items.
   *
   *  @return the total count
   */
  public int getTotalCount() {
    return totalCount;
  }

  /**
   * Returns the number of tops.
   *
   * @return the top count
   */
  public int getTopCount() {
    return topCount;
  }

  /**
   * Returns the number of bottoms.
   *
   * @return the bottom count
   */
  public int getBottomCount() {
    return bottomCount;
  }
}
