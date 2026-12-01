package use_case.load_grocery_list;

import entity.GroceryItem;
import java.util.List;

/**
 * The storage the Load Grocery List use case needs: it reads the grocery list
 * that was saved last.
 */
public interface LoadGroceryListDataAccessInterface {

  /**
   * Returns the most recently saved grocery list.
   *
   * @return the items in display order; an empty list if no list has been
   *         saved, never null
   */
  List<GroceryItem> getGroceryList();
}
