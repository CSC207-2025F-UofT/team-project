package interface_adapter.grocery_list;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.check_off_grocery_item.CheckOffGroceryItemOutputData;

class CheckOffGroceryItemPresenterTest {

  private final GroceryListViewModel viewModel = new GroceryListViewModel();
  private final CheckOffGroceryItemPresenter presenter =
      new CheckOffGroceryItemPresenter(viewModel);
  private final int[] notified = {0};

  CheckOffGroceryItemPresenterTest() {
    viewModel
        .getState()
        .setItems(
            List.of(new GroceryListItem("Onion", "1"), new GroceryListItem("Garlic", "2 cloves")));
    viewModel.addListener(() -> notified[0]++);
  }

  @Test
  void successChecksOnlyThatLineAndClearsError() {
    viewModel.getState().setErrorMessage("old error");

    presenter.prepareSuccessView(new CheckOffGroceryItemOutputData("Garlic", true));

    List<GroceryListItem> items = viewModel.getState().getItems();
    assertFalse(items.get(0).isChecked());
    assertTrue(items.get(1).isChecked());
    assertEquals("Garlic", items.get(1).getIngredientName());
    assertEquals("2 cloves", items.get(1).getMeasures());
    assertNull(viewModel.getState().getErrorMessage());
    assertEquals(1, notified[0]);
  }

  @Test
  void successCanUncheck() {
    presenter.prepareSuccessView(new CheckOffGroceryItemOutputData("Onion", true));
    presenter.prepareSuccessView(new CheckOffGroceryItemOutputData("Onion", false));

    assertFalse(viewModel.getState().getItems().get(0).isChecked());
  }

  @Test
  void failureSetsErrorAndKeepsLines() {
    presenter.prepareFailView("Saffron is not on your grocery list.");

    assertEquals("Saffron is not on your grocery list.", viewModel.getState().getErrorMessage());
    assertEquals(2, viewModel.getState().getItems().size());
    assertFalse(viewModel.getState().getItems().get(0).isChecked());
    assertEquals(1, notified[0]);
  }
}
