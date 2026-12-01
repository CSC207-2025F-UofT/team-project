package use_case.check_off_grocery_item;

/**
 * Input boundary for the Check Off Grocery Item use case. The controller calls
 * this when the user ticks or unticks an item on the grocery list.
 */
public interface CheckOffGroceryItemInputBoundary {

  /**
   * Marks the item as bought or not bought, saves the list and presents the
   * result. Presents an error if the item is not on the saved list.
   *
   * @param inputData the item and whether it should be checked
   */
  void execute(CheckOffGroceryItemInputData inputData);
}
