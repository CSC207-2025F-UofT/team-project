package interface_adapter.grocery_list;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.load_grocery_list.LoadGroceryListOutputData;
import use_case.load_grocery_list.SavedGroceryItem;

class LoadGroceryListPresenterTest {

  @Test
  void savedListFillsStateAndClearsError() {
    // Arrange: a view model showing an old error, and a listener counting updates
    GroceryListViewModel viewModel = new GroceryListViewModel();
    viewModel.getState().setErrorMessage("Add meals to your plan first.");
    int[] notified = {0};
    viewModel.addListener(() -> notified[0]++);
    LoadGroceryListPresenter presenter = new LoadGroceryListPresenter(viewModel);

    // Act
    presenter.prepareSuccessView(
        new LoadGroceryListOutputData(
            List.of(
                new SavedGroceryItem("Onion", List.of("1", "1", "2 slices"), false),
                new SavedGroceryItem("Salt", List.of(), true))));

    // Assert: lines formatted like a generated list, error cleared, view told
    List<GroceryListItem> items = viewModel.getState().getItems();
    assertEquals(2, items.size());
    assertEquals("Onion", items.get(0).getIngredientName());
    assertEquals("1 × 2, 2 slices", items.get(0).getMeasures());
    assertFalse(items.get(0).isChecked());
    assertEquals("Salt", items.get(1).getIngredientName());
    assertEquals("", items.get(1).getMeasures());
    assertTrue(items.get(1).isChecked());
    assertNull(viewModel.getState().getErrorMessage());
    assertEquals(1, notified[0]);
  }

  @Test
  void emptySavedListShowsNoItems() {
    GroceryListViewModel viewModel = new GroceryListViewModel();

    new LoadGroceryListPresenter(viewModel)
        .prepareSuccessView(new LoadGroceryListOutputData(List.of()));

    assertTrue(viewModel.getState().getItems().isEmpty());
  }
}
