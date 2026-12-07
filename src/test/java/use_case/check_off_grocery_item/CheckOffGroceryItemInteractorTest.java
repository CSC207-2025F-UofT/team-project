package use_case.check_off_grocery_item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.GroceryItem;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CheckOffGroceryItemInteractor}, using a storage double that counts saves and a
 * presenter that records what it receives.
 */
class CheckOffGroceryItemInteractorTest {

  /** Hands out copies of the saved list, like the SQLite DAO, and counts saves. */
  private static class CountingDataAccess implements CheckOffGroceryItemDataAccessInterface {
    private List<GroceryItem> saved = new ArrayList<>();
    int saves;

    CountingDataAccess(GroceryItem... items) {
      saved = copy(List.of(items));
    }

    @Override
    public List<GroceryItem> getGroceryList() {
      return copy(saved);
    }

    @Override
    public void saveGroceryList(List<GroceryItem> items) {
      saved = copy(items);
      saves++;
    }

    GroceryItem savedItem(int index) {
      return saved.get(index);
    }

    private static List<GroceryItem> copy(List<GroceryItem> items) {
      List<GroceryItem> copies = new ArrayList<>();
      for (GroceryItem item : items) {
        copies.add(new GroceryItem(item.getIngredientName(), item.getMeasures(), item.isChecked()));
      }
      return copies;
    }
  }

  private static class RecordingPresenter implements CheckOffGroceryItemOutputBoundary {
    CheckOffGroceryItemOutputData outputData;
    String error;

    @Override
    public void prepareSuccessView(CheckOffGroceryItemOutputData outputData) {
      this.outputData = outputData;
    }

    @Override
    public void prepareFailView(String error) {
      this.error = error;
    }
  }

  private final RecordingPresenter presenter = new RecordingPresenter();

  @Test
  void checkingAnItemSavesTheTick() {
    // Arrange: a list of two unchecked items
    CountingDataAccess dataAccess =
        new CountingDataAccess(
            new GroceryItem("Onion", List.of("1")), new GroceryItem("Garlic", List.of("2")));

    // Act: tick Garlic
    new CheckOffGroceryItemInteractor(dataAccess, presenter)
        .execute(new CheckOffGroceryItemInputData("Garlic", true));

    // Assert: only Garlic is saved as checked, and the presenter is told
    assertFalse(dataAccess.savedItem(0).isChecked());
    assertTrue(dataAccess.savedItem(1).isChecked());
    assertEquals(1, dataAccess.saves);
    assertEquals("Garlic", presenter.outputData.getIngredientName());
    assertTrue(presenter.outputData.isChecked());
    assertNull(presenter.error);
  }

  @Test
  void uncheckingAnItemSavesTheUntick() {
    CountingDataAccess dataAccess =
        new CountingDataAccess(new GroceryItem("Onion", List.of("1"), true));

    new CheckOffGroceryItemInteractor(dataAccess, presenter)
        .execute(new CheckOffGroceryItemInputData("Onion", false));

    assertFalse(dataAccess.savedItem(0).isChecked());
    assertEquals(1, dataAccess.saves);
    assertFalse(presenter.outputData.isChecked());
  }

  @Test
  void itemNotInTheListPresentsErrorAndSavesNothing() {
    CountingDataAccess dataAccess = new CountingDataAccess(new GroceryItem("Onion", List.of()));

    new CheckOffGroceryItemInteractor(dataAccess, presenter)
        .execute(new CheckOffGroceryItemInputData("Saffron", true));

    assertEquals("Saffron is not on your grocery list.", presenter.error);
    assertNull(presenter.outputData);
    assertEquals(0, dataAccess.saves);
    assertFalse(dataAccess.savedItem(0).isChecked());
  }

  @Test
  void emptyListPresentsError() {
    new CheckOffGroceryItemInteractor(new CountingDataAccess(), presenter)
        .execute(new CheckOffGroceryItemInputData("Onion", true));

    assertEquals("Onion is not on your grocery list.", presenter.error);
  }

  @Test
  void nullNamePresentsError() {
    CountingDataAccess dataAccess = new CountingDataAccess(new GroceryItem("Onion", List.of()));

    new CheckOffGroceryItemInteractor(dataAccess, presenter)
        .execute(new CheckOffGroceryItemInputData(null, true));

    assertEquals("null is not on your grocery list.", presenter.error);
    assertEquals(0, dataAccess.saves);
  }

  @Test
  void nameIsMatchedIgnoringCaseAndPresentedAsSaved() {
    CountingDataAccess dataAccess = new CountingDataAccess(new GroceryItem("Onion", List.of()));

    new CheckOffGroceryItemInteractor(dataAccess, presenter)
        .execute(new CheckOffGroceryItemInputData("onion", true));

    assertTrue(dataAccess.savedItem(0).isChecked());
    assertEquals("Onion", presenter.outputData.getIngredientName());
  }

  @Test
  void tickingAnAlreadyCheckedItemChangesNothing() {
    CountingDataAccess dataAccess =
        new CountingDataAccess(new GroceryItem("Onion", List.of(), true));

    new CheckOffGroceryItemInteractor(dataAccess, presenter)
        .execute(new CheckOffGroceryItemInputData("Onion", true));

    assertTrue(dataAccess.savedItem(0).isChecked());
    assertEquals(0, dataAccess.saves);
    assertTrue(presenter.outputData.isChecked());
  }
}
