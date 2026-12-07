package use_case.load_grocery_list;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryGroceryListDataAccessObject;
import entity.GroceryItem;
import entity.MealPlan;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link LoadGroceryListInteractor}, using in-memory storage and a presenter that records
 * what it receives.
 */
class LoadGroceryListInteractorTest {

  private static class RecordingPresenter implements LoadGroceryListOutputBoundary {
    LoadGroceryListOutputData outputData;

    @Override
    public void prepareSuccessView(LoadGroceryListOutputData outputData) {
      this.outputData = outputData;
    }
  }

  private final InMemoryGroceryListDataAccessObject dataAccess =
      new InMemoryGroceryListDataAccessObject(() -> new MealPlan(LocalDate.of(2026, 11, 30)));

  @Test
  void nothingSavedPresentsEmptyList() {
    RecordingPresenter presenter = new RecordingPresenter();

    new LoadGroceryListInteractor(dataAccess, presenter).execute();

    assertNotNull(presenter.outputData);
    assertTrue(presenter.outputData.getItems().isEmpty());
  }

  @Test
  void savedListIsPresentedInOrderWithCheckedState() {
    // Arrange: a saved list with one checked item
    dataAccess.saveGroceryList(
        List.of(
            new GroceryItem("Onion", List.of("1", "2 slices")),
            new GroceryItem("Salt", List.of(), true)));
    RecordingPresenter presenter = new RecordingPresenter();

    // Act
    new LoadGroceryListInteractor(dataAccess, presenter).execute();

    // Assert: same order, measures and checked state
    List<SavedGroceryItem> items = presenter.outputData.getItems();
    assertEquals(2, items.size());
    assertEquals("Onion", items.get(0).getIngredientName());
    assertEquals(List.of("1", "2 slices"), items.get(0).getMeasures());
    assertFalse(items.get(0).isChecked());
    assertEquals("Salt", items.get(1).getIngredientName());
    assertTrue(items.get(1).getMeasures().isEmpty());
    assertTrue(items.get(1).isChecked());
  }

  @Test
  void outputDataIsCopiedAndReadOnly() {
    List<SavedGroceryItem> source = new ArrayList<>();
    source.add(new SavedGroceryItem("Onion", List.of("1"), false));
    LoadGroceryListOutputData outputData = new LoadGroceryListOutputData(source);

    source.clear();

    assertEquals(1, outputData.getItems().size());
    assertThrows(UnsupportedOperationException.class, () -> outputData.getItems().clear());
    assertThrows(
        UnsupportedOperationException.class,
        () -> outputData.getItems().get(0).getMeasures().add("2"));
  }
}
