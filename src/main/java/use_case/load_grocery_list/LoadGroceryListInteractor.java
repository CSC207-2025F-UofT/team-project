package use_case.load_grocery_list;

import entity.GroceryItem;
import java.util.ArrayList;
import java.util.List;

/**
 * Shows the grocery list saved in an earlier session, so it is still there
 * after the app restarts (supports Use Case 4).
 *
 * <p>The list is a saved snapshot: it does not change when the meal plan
 * changes. The user presses Generate to rebuild it from the current plan.</p>
 */
public class LoadGroceryListInteractor implements LoadGroceryListInputBoundary {

  private final LoadGroceryListDataAccessInterface dataAccess;
  private final LoadGroceryListOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param dataAccess where the saved list is read from
   * @param presenter  where the list is sent
   */
  public LoadGroceryListInteractor(LoadGroceryListDataAccessInterface dataAccess,
                                   LoadGroceryListOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute() {
    List<SavedGroceryItem> items = new ArrayList<>();
    for (GroceryItem item : dataAccess.getGroceryList()) {
      items.add(new SavedGroceryItem(
          item.getIngredientName(), item.getMeasures(), item.isChecked()));
    }
    presenter.prepareSuccessView(new LoadGroceryListOutputData(items));
  }
}
