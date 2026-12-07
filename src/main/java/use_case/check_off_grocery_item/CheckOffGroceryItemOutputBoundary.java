package use_case.check_off_grocery_item;

/**
 * Output boundary for the Check Off Grocery Item use case. The presenter implements this to update
 * the grocery list screen.
 */
public interface CheckOffGroceryItemOutputBoundary {

  /**
   * Shows the item's new checked state.
   *
   * @param outputData the item and its checked state
   */
  void prepareSuccessView(CheckOffGroceryItemOutputData outputData);

  /**
   * Shows why the item could not be changed.
   *
   * @param error a message for the user
   */
  void prepareFailView(String error);
}
