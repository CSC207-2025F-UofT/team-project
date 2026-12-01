package interface_adapter.grocery_list;

import use_case.check_off_grocery_item.CheckOffGroceryItemOutputBoundary;
import use_case.check_off_grocery_item.CheckOffGroceryItemOutputData;

/**
 * Turns Check Off Grocery Item results into grocery list screen state.
 */
public class CheckOffGroceryItemPresenter implements CheckOffGroceryItemOutputBoundary {

  private final GroceryListViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the grocery list view model to update
   */
  public CheckOffGroceryItemPresenter(GroceryListViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Shows the item's new checked state and clears any earlier error.
   *
   * @param outputData the item and its checked state
   */
  @Override
  public void prepareSuccessView(CheckOffGroceryItemOutputData outputData) {
    GroceryListState state = viewModel.getState();
    state.setItemChecked(outputData.getIngredientName(), outputData.isChecked());
    state.setErrorMessage(null);
    viewModel.notifyStateChanged();
  }

  /**
   * Shows why the item could not be changed. The lines stay as they were, so
   * the view puts the checkbox back.
   *
   * @param error a message for the user
   */
  @Override
  public void prepareFailView(String error) {
    viewModel.getState().setErrorMessage(error);
    viewModel.notifyStateChanged();
  }
}
