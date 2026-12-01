package use_case.check_off_grocery_item;

import entity.GroceryItem;
import java.util.List;

/**
 * The storage the Check Off Grocery Item use case needs: it reads the saved
 * grocery list and saves it again after an item is checked or unchecked.
 */
public interface CheckOffGroceryItemDataAccessInterface {

  /**
   * Returns the most recently saved grocery list.
   *
   * @return the items in display order; an empty list if no list has been
   *         saved, never null
   */
  List<GroceryItem> getGroceryList();

  /**
   * Saves the grocery list, replacing the previously saved one.
   *
   * @param items the items, in display order, with their checked state
   */
  void saveGroceryList(List<GroceryItem> items);
}
