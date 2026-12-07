package use_case.load_grocery_list;

/**
 * Output boundary for the Load Grocery List use case. The presenter implements this to show the
 * saved list.
 */
public interface LoadGroceryListOutputBoundary {

  /**
   * Shows the saved grocery list.
   *
   * @param outputData the saved items, possibly none
   */
  void prepareSuccessView(LoadGroceryListOutputData outputData);
}
