package interface_adapter.grocery_list;

import use_case.load_grocery_list.LoadGroceryListInputBoundary;

/**
 * Asks for the saved grocery list, so the grocery list screen shows it at
 * startup.
 */
public class LoadGroceryListController {

  private final LoadGroceryListInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the Load Grocery List use case
   */
  public LoadGroceryListController(LoadGroceryListInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Shows the grocery list saved last.
   */
  public void execute() {
    interactor.execute();
  }
}
