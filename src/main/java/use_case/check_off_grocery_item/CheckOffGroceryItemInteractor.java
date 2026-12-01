package use_case.check_off_grocery_item;

import entity.GroceryItem;
import java.util.List;

/**
 * Checks a grocery item off as bought, or unchecks it, and saves the list so
 * the tick is still there after the app restarts (post-MVP use case: Check
 * Off Grocery Item).
 *
 * <p>Items are matched by ingredient name, ignoring case, the same way
 * Generate Grocery List combines them, so names on a list are unique. The
 * checked state changes only through {@link GroceryItem#toggleChecked()}.</p>
 */
public class CheckOffGroceryItemInteractor implements CheckOffGroceryItemInputBoundary {

  private final CheckOffGroceryItemDataAccessInterface dataAccess;
  private final CheckOffGroceryItemOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param dataAccess where the grocery list is read from and saved to
   * @param presenter  where the result is sent
   */
  public CheckOffGroceryItemInteractor(CheckOffGroceryItemDataAccessInterface dataAccess,
                                       CheckOffGroceryItemOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(CheckOffGroceryItemInputData inputData) {
    List<GroceryItem> items = dataAccess.getGroceryList();
    GroceryItem item = find(items, inputData.getIngredientName());
    if (item == null) {
      presenter.prepareFailView(
          inputData.getIngredientName() + " is not on your grocery list.");
      return;
    }

    if (item.isChecked() != inputData.isChecked()) {
      item.toggleChecked();
      dataAccess.saveGroceryList(items);
    }
    presenter.prepareSuccessView(
        new CheckOffGroceryItemOutputData(item.getIngredientName(), item.isChecked()));
  }

  /** Returns the item with the given name, ignoring case, or null if there is none. */
  private static GroceryItem find(List<GroceryItem> items, String ingredientName) {
    if (ingredientName == null) {
      return null;
    }
    for (GroceryItem item : items) {
      if (item.getIngredientName().equalsIgnoreCase(ingredientName)) {
        return item;
      }
    }
    return null;
  }
}
