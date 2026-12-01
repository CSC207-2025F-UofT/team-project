package use_case.load_grocery_list;

/**
 * Input boundary for the Load Grocery List use case. The app calls this at
 * startup, so the grocery list generated in an earlier session is shown again.
 */
public interface LoadGroceryListInputBoundary {

  /**
   * Reads the saved grocery list and presents it. Presents an empty list if
   * none has been saved yet.
   */
  void execute();
}
