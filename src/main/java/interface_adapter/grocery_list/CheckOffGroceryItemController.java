package interface_adapter.grocery_list;

import use_case.check_off_grocery_item.CheckOffGroceryItemInputBoundary;
import use_case.check_off_grocery_item.CheckOffGroceryItemInputData;

/**
 * Turns a tick or untick on the grocery list screen into a Check Off Grocery
 * Item call.
 */
public class CheckOffGroceryItemController {

  private final CheckOffGroceryItemInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the Check Off Grocery Item use case
   */
  public CheckOffGroceryItemController(CheckOffGroceryItemInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Marks an item as bought or not bought.
   *
   * @param ingredientName the item's ingredient name, as shown on the list
   * @param checked        true if the user ticked the item, false if they unticked it
   */
  public void execute(String ingredientName, boolean checked) {
    interactor.execute(new CheckOffGroceryItemInputData(ingredientName, checked));
  }
}
