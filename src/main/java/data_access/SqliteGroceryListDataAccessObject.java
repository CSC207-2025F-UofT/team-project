package data_access;

import entity.GroceryItem;
import entity.MealPlan;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import use_case.check_off_grocery_item.CheckOffGroceryItemDataAccessInterface;
import use_case.generate_grocery_list.GenerateGroceryListDataAccessInterface;
import use_case.load_grocery_list.LoadGroceryListDataAccessInterface;

/**
 * Keeps the grocery list in a SQLite database file, so the last generated list
 * and its checked items are still there after the app closes. A drop-in for
 * {@link InMemoryGroceryListDataAccessObject}.
 *
 * <p>Schema:</p>
 * <pre>
 * grocery_items(position INTEGER PRIMARY KEY, ingredient_name TEXT NOT NULL,
 *               checked INTEGER NOT NULL)
 * grocery_item_measures(item_position INTEGER NOT NULL, position INTEGER NOT NULL,
 *                       measure TEXT NOT NULL,
 *                       PRIMARY KEY (item_position, position))
 * </pre>
 *
 * <p>The plan is not stored here. Like the in-memory version, each
 * {@link #getMealPlan()} asks the given source again.</p>
 *
 * <p>Each method opens its own connection and closes it before returning. Every
 * {@link SQLException} is rethrown as a {@link GroceryListStorageException}.</p>
 */
public class SqliteGroceryListDataAccessObject
    implements GenerateGroceryListDataAccessInterface, LoadGroceryListDataAccessInterface,
    CheckOffGroceryItemDataAccessInterface {

  private static final String CREATE_ITEMS_TABLE =
      "CREATE TABLE IF NOT EXISTS grocery_items ("
          + "position INTEGER PRIMARY KEY, "
          + "ingredient_name TEXT NOT NULL, "
          + "checked INTEGER NOT NULL)";

  private static final String CREATE_MEASURES_TABLE =
      "CREATE TABLE IF NOT EXISTS grocery_item_measures ("
          + "item_position INTEGER NOT NULL, "
          + "position INTEGER NOT NULL, "
          + "measure TEXT NOT NULL, "
          + "PRIMARY KEY (item_position, position))";

  // LEFT JOIN keeps items with no measures; their measure column is NULL.
  private static final String SELECT_LIST =
      "SELECT i.position, i.ingredient_name, i.checked, m.measure "
          + "FROM grocery_items i "
          + "LEFT JOIN grocery_item_measures m ON m.item_position = i.position "
          + "ORDER BY i.position, m.position";

  private static final String DELETE_ITEMS = "DELETE FROM grocery_items";

  private static final String DELETE_MEASURES = "DELETE FROM grocery_item_measures";

  private static final String INSERT_ITEM =
      "INSERT INTO grocery_items (position, ingredient_name, checked) VALUES (?, ?, ?)";

  private static final String INSERT_MEASURE =
      "INSERT INTO grocery_item_measures (item_position, position, measure) VALUES (?, ?, ?)";

  private final String url;
  private final Supplier<MealPlan> mealPlanSource;

  /**
   * Opens (or creates) the database at the given URL and makes sure both tables
   * exist.
   *
   * @param url            a JDBC URL such as {@code "jdbc:sqlite:solid_meals.db"}
   * @param mealPlanSource gives the current plan each time it is called, such as
   *                       {@code mealPlanDataAccess::getMealPlan}
   * @throws GroceryListStorageException if the database cannot be opened
   */
  public SqliteGroceryListDataAccessObject(String url, Supplier<MealPlan> mealPlanSource) {
    this.url = url;
    this.mealPlanSource = mealPlanSource;
    try (Connection connection = DriverManager.getConnection(url);
         Statement statement = connection.createStatement()) {
      statement.execute(CREATE_ITEMS_TABLE);
      statement.execute(CREATE_MEASURES_TABLE);
    } catch (SQLException e) {
      throw new GroceryListStorageException("Could not open grocery database at " + url, e);
    }
  }

  /**
   * Returns the current plan from the source given to the constructor.
   *
   * @return the current plan
   */
  @Override
  public MealPlan getMealPlan() {
    return mealPlanSource.get();
  }

  /**
   * Replaces the saved list with the given items, keeping their order and
   * checked state. Either the whole list is saved or nothing changes.
   *
   * @param items the items of the new list, in display order
   */
  @Override
  public void saveGroceryList(List<GroceryItem> items) {
    try (Connection connection = DriverManager.getConnection(url)) {
      connection.setAutoCommit(false);
      try {
        replaceList(connection, items);
        connection.commit();
      } catch (SQLException e) {
        connection.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw new GroceryListStorageException("Could not save the grocery list", e);
    }
  }

  @Override
  public List<GroceryItem> getGroceryList() {
    List<GroceryItem> items = new ArrayList<>();
    try (Connection connection = DriverManager.getConnection(url);
         PreparedStatement statement = connection.prepareStatement(SELECT_LIST);
         ResultSet row = statement.executeQuery()) {
      int currentPosition = -1;
      GroceryItem current = null;
      while (row.next()) {
        int position = row.getInt("position");
        if (current == null || position != currentPosition) {
          current = new GroceryItem(row.getString("ingredient_name"), List.of(),
              row.getInt("checked") != 0);
          items.add(current);
          currentPosition = position;
        }
        current.addMeasure(row.getString("measure"));
      }
    } catch (SQLException e) {
      throw new GroceryListStorageException("Could not load the grocery list", e);
    }
    return items;
  }

  /** Deletes every saved row, then inserts the given items and their measures. */
  private void replaceList(Connection connection, List<GroceryItem> items) throws SQLException {
    try (Statement delete = connection.createStatement();
         PreparedStatement insertItem = connection.prepareStatement(INSERT_ITEM);
         PreparedStatement insertMeasure = connection.prepareStatement(INSERT_MEASURE)) {
      delete.executeUpdate(DELETE_MEASURES);
      delete.executeUpdate(DELETE_ITEMS);

      for (int position = 0; position < items.size(); position++) {
        GroceryItem item = items.get(position);
        insertItem.setInt(1, position);
        insertItem.setString(2, item.getIngredientName());
        insertItem.setInt(3, item.isChecked() ? 1 : 0);
        insertItem.executeUpdate();

        List<String> measures = item.getMeasures();
        for (int measurePosition = 0; measurePosition < measures.size(); measurePosition++) {
          insertMeasure.setInt(1, position);
          insertMeasure.setInt(2, measurePosition);
          insertMeasure.setString(3, measures.get(measurePosition));
          insertMeasure.executeUpdate();
        }
      }
    }
  }
}
