package use_case.load_grocery_list;

import java.util.List;

/**
 * The saved grocery list as plain data for the presenter, in display order.
 * Immutable.
 */
public class LoadGroceryListOutputData {

  private final List<SavedGroceryItem> items;

  /**
   * Creates the output data from a copy of the given items.
   *
   * @param items the saved items, in display order
   */
  public LoadGroceryListOutputData(List<SavedGroceryItem> items) {
    this.items = List.copyOf(items);
  }

  /**
   * Returns the saved items in display order.
   *
   * @return a read-only list, empty if no list has been saved
   */
  public List<SavedGroceryItem> getItems() {
    return items;
  }
}
