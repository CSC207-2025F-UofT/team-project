package interface_adapter.grocery_list;

import java.util.ArrayList;
import java.util.List;
import use_case.load_grocery_list.LoadGroceryListOutputBoundary;
import use_case.load_grocery_list.LoadGroceryListOutputData;
import use_case.load_grocery_list.SavedGroceryItem;

/** Turns the saved grocery list into grocery list screen state. */
public class LoadGroceryListPresenter implements LoadGroceryListOutputBoundary {

  private final GroceryListViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the grocery list view model to update
   */
  public LoadGroceryListPresenter(GroceryListViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Shows the saved list, one line per ingredient with its checked state, and clears any error.
   *
   * @param outputData the saved list, possibly empty
   */
  @Override
  public void prepareSuccessView(LoadGroceryListOutputData outputData) {
    List<GroceryListItem> items = new ArrayList<>();
    for (SavedGroceryItem item : outputData.getItems()) {
      items.add(
          new GroceryListItem(
              item.getIngredientName(),
              GroceryMeasureFormatter.format(item.getMeasures()),
              item.isChecked()));
    }
    GroceryListState state = viewModel.getState();
    state.setItems(items);
    state.setErrorMessage(null);
    viewModel.notifyStateChanged();
  }
}
