package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.GroceryItem;
import entity.MealPlan;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link SqliteGroceryListDataAccessObject}. Each test gets its own empty database file
 * in a fresh temporary folder, so tests never share data.
 */
class SqliteGroceryListDataAccessObjectTest {

  @TempDir Path tempDir;

  @Test
  void emptyDatabaseHasEmptyList() {
    // Arrange: a DAO on a brand-new database file
    SqliteGroceryListDataAccessObject dataAccess = newDataAccess();

    // Act and Assert: the list is not null and is empty
    List<GroceryItem> items = dataAccess.getGroceryList();
    assertNotNull(items);
    assertTrue(items.isEmpty());
  }

  @Test
  void savedListLoadsWithOrderMeasuresAndCheckedState() {
    // Arrange: three items, one checked, one with no measures
    SqliteGroceryListDataAccessObject dataAccess = newDataAccess();
    List<GroceryItem> items =
        List.of(
            new GroceryItem("Onion", List.of("1", "2 slices")),
            new GroceryItem("Salt", List.of(), true),
            new GroceryItem("Garlic", List.of("3 cloves")));

    // Act: save, then load
    dataAccess.saveGroceryList(items);
    List<GroceryItem> loaded = dataAccess.getGroceryList();

    // Assert: same items, same order, same measures and checked state
    assertEquals(3, loaded.size());
    assertItem(loaded.get(0), "Onion", List.of("1", "2 slices"), false);
    assertItem(loaded.get(1), "Salt", List.of(), true);
    assertItem(loaded.get(2), "Garlic", List.of("3 cloves"), false);
  }

  @Test
  void savingReplacesThePreviousList() {
    // Arrange: a saved list of two items
    SqliteGroceryListDataAccessObject dataAccess = newDataAccess();
    dataAccess.saveGroceryList(
        List.of(
            new GroceryItem("Pasta", List.of("500g"), true),
            new GroceryItem("Tomato", List.of("2"))));

    // Act: save a new, shorter list
    dataAccess.saveGroceryList(List.of(new GroceryItem("Rice", List.of("1 cup"))));

    // Assert: only the new list remains, with no measures left over from the old one
    List<GroceryItem> loaded = dataAccess.getGroceryList();
    assertEquals(1, loaded.size());
    assertItem(loaded.get(0), "Rice", List.of("1 cup"), false);
  }

  @Test
  void savingAnEmptyListClearsIt() {
    SqliteGroceryListDataAccessObject dataAccess = newDataAccess();
    dataAccess.saveGroceryList(List.of(new GroceryItem("Pasta", List.of("500g"))));

    dataAccess.saveGroceryList(List.of());

    assertTrue(dataAccess.getGroceryList().isEmpty());
  }

  @Test
  void listSurvivesReopeningTheSameFile() {
    // Arrange: save with one DAO, the way the app does before it closes
    String url = databaseUrl();
    new SqliteGroceryListDataAccessObject(url, this::emptyPlan)
        .saveGroceryList(List.of(new GroceryItem("Onion", List.of("1"), true)));

    // Act: open the same file again, the way the app does when it restarts
    List<GroceryItem> loaded =
        new SqliteGroceryListDataAccessObject(url, this::emptyPlan).getGroceryList();

    // Assert: the list and its checked state are still there
    assertEquals(1, loaded.size());
    assertItem(loaded.get(0), "Onion", List.of("1"), true);
  }

  @Test
  void getMealPlanAsksTheSourceEachTime() {
    MealPlan first = emptyPlan();
    MealPlan second = emptyPlan();
    MealPlan[] current = {first};
    SqliteGroceryListDataAccessObject dataAccess =
        new SqliteGroceryListDataAccessObject(databaseUrl(), () -> current[0]);

    assertSame(first, dataAccess.getMealPlan());
    current[0] = second;
    assertSame(second, dataAccess.getMealPlan());
  }

  @Test
  void unopenableDatabaseThrowsStorageException() {
    // A database file inside a folder that does not exist cannot be created
    String url = "jdbc:sqlite:" + tempDir.resolve("missing").resolve("grocery.db");

    GroceryListStorageException exception =
        assertThrows(
            GroceryListStorageException.class,
            () -> new SqliteGroceryListDataAccessObject(url, this::emptyPlan));
    assertTrue(exception.getMessage().contains(url));
    assertTrue(exception.getCause() instanceof SQLException);
  }

  @Test
  void saveAndLoadFailWithStorageExceptionWhenTablesAreGone() throws Exception {
    // Arrange: a working DAO whose tables are then dropped behind its back
    String url = databaseUrl();
    SqliteGroceryListDataAccessObject dataAccess =
        new SqliteGroceryListDataAccessObject(url, this::emptyPlan);
    try (Connection connection = DriverManager.getConnection(url);
        Statement statement = connection.createStatement()) {
      statement.execute("DROP TABLE grocery_items");
      statement.execute("DROP TABLE grocery_item_measures");
    }

    // Act and Assert: both operations report a storage error
    assertThrows(GroceryListStorageException.class, dataAccess::getGroceryList);
    assertThrows(
        GroceryListStorageException.class,
        () -> dataAccess.saveGroceryList(List.of(new GroceryItem("Onion", List.of()))));
  }

  private SqliteGroceryListDataAccessObject newDataAccess() {
    return new SqliteGroceryListDataAccessObject(databaseUrl(), this::emptyPlan);
  }

  private String databaseUrl() {
    return "jdbc:sqlite:" + tempDir.resolve("grocery.db");
  }

  private MealPlan emptyPlan() {
    return new MealPlan(LocalDate.of(2026, 11, 30));
  }

  private static void assertItem(
      GroceryItem item, String name, List<String> measures, boolean checked) {
    assertEquals(name, item.getIngredientName());
    assertEquals(measures, item.getMeasures());
    if (checked) {
      assertTrue(item.isChecked());
    } else {
      assertFalse(item.isChecked());
    }
  }
}
