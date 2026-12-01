package data_access;

import entity.Ingredient;
import entity.Recipe;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import use_case.add_meal_to_plan.SavedRecipeLookup;
import use_case.edit_saved_recipe.EditSavedRecipeDataAccessInterface;
import use_case.save_recipe.SaveRecipeDataAccessInterface;
import use_case.undo_edit.UndoEditDataAccessInterface;
import use_case.view_recipe_details.ViewRecipeDetailsDataAccessInterface;
import use_case.view_saved_recipes.ViewSavedRecipesDataAccessInterface;

/**
 * Keeps the user's saved recipes in a SQLite database file, so they are still
 * there after the app closes. A drop-in for {@link InMemoryRecipeDataAccessObject}.
 *
 * <p>Schema:</p>
 * <pre>
 * recipes(api_id TEXT PRIMARY KEY, saved_order INTEGER NOT NULL,
 *         name TEXT NOT NULL, category TEXT NOT NULL, instructions TEXT NOT NULL,
 *         image_url TEXT NOT NULL, servings INTEGER NOT NULL, user_notes TEXT NOT NULL)
 * recipe_ingredients(api_id TEXT NOT NULL, position INTEGER NOT NULL,
 *                    name TEXT NOT NULL, measure TEXT NOT NULL,
 *                    PRIMARY KEY (api_id, position))
 * </pre>
 *
 * <p>{@code saved_order} records when a recipe was first saved. Saving the same
 * recipe again updates it but keeps its place in the list.</p>
 *
 * <p>Each method opens its own connection and closes it before returning. Every
 * {@link SQLException} is rethrown as a {@link RecipeStorageException}.</p>
 */
public class SqliteRecipeDataAccessObject
    implements SaveRecipeDataAccessInterface, SavedRecipeLookup,
    ViewSavedRecipesDataAccessInterface, EditSavedRecipeDataAccessInterface,
        ViewRecipeDetailsDataAccessInterface, UndoEditDataAccessInterface {

  private static final String CREATE_RECIPES_TABLE =
      "CREATE TABLE IF NOT EXISTS recipes ("
          + "api_id TEXT PRIMARY KEY, "
          + "saved_order INTEGER NOT NULL, "
          + "name TEXT NOT NULL, "
          + "category TEXT NOT NULL, "
          + "instructions TEXT NOT NULL, "
          + "image_url TEXT NOT NULL, "
          + "servings INTEGER NOT NULL, "
          + "user_notes TEXT NOT NULL)";

  private static final String CREATE_INGREDIENTS_TABLE =
      "CREATE TABLE IF NOT EXISTS recipe_ingredients ("
          + "api_id TEXT NOT NULL, "
          + "position INTEGER NOT NULL, "
          + "name TEXT NOT NULL, "
          + "measure TEXT NOT NULL, "
          + "PRIMARY KEY (api_id, position))";

  private static final String SELECT_EXISTS =
      "SELECT 1 FROM recipes WHERE api_id = ?";

  private static final String SELECT_ONE_RECIPE =
      "SELECT * FROM recipes WHERE api_id = ?";

  private static final String SELECT_ALL_RECIPES =
      "SELECT * FROM recipes ORDER BY saved_order";

  private static final String SELECT_INGREDIENTS =
      "SELECT name, measure FROM recipe_ingredients WHERE api_id = ? ORDER BY position";

  // A new recipe goes after the last one saved. A re-saved recipe keeps its
  // saved_order, because saved_order is not in the DO UPDATE SET list.
  private static final String UPSERT_RECIPE =
      "INSERT INTO recipes (api_id, saved_order, name, category, instructions, "
          + "image_url, servings, user_notes) "
          + "VALUES (?, (SELECT COALESCE(MAX(saved_order), 0) + 1 FROM recipes), "
          + "?, ?, ?, ?, ?, ?) "
          + "ON CONFLICT(api_id) DO UPDATE SET "
          + "name = excluded.name, "
          + "category = excluded.category, "
          + "instructions = excluded.instructions, "
          + "image_url = excluded.image_url, "
          + "servings = excluded.servings, "
          + "user_notes = excluded.user_notes";

  private static final String DELETE_INGREDIENTS =
      "DELETE FROM recipe_ingredients WHERE api_id = ?";

  private static final String INSERT_INGREDIENT =
      "INSERT INTO recipe_ingredients (api_id, position, name, measure) VALUES (?, ?, ?, ?)";

  private final String url;

  /**
   * Opens (or creates) the database at the given URL and makes sure both tables
   * exist.
   *
   * @param url a JDBC URL such as {@code "jdbc:sqlite:solid_meals.db"}
   * @throws RecipeStorageException if the database cannot be opened
   */
  public SqliteRecipeDataAccessObject(String url) {
    this.url = url;
    try (Connection connection = DriverManager.getConnection(url);
         Statement statement = connection.createStatement()) {
      statement.execute(CREATE_RECIPES_TABLE);
      statement.execute(CREATE_INGREDIENTS_TABLE);
    } catch (SQLException e) {
      throw new RecipeStorageException("Could not open recipe database at " + url, e);
    }
  }

  @Override
  public boolean existsByApiId(String apiId) {
    try (Connection connection = DriverManager.getConnection(url);
         PreparedStatement statement = connection.prepareStatement(SELECT_EXISTS)) {
      statement.setString(1, apiId);
      try (ResultSet row = statement.executeQuery()) {
        return row.next();
      }
    } catch (SQLException e) {
      throw new RecipeStorageException("Could not check recipe " + apiId, e);
    }
  }

  @Override
  public void save(Recipe recipe) {
    try (Connection connection = DriverManager.getConnection(url)) {
      connection.setAutoCommit(false);
      try {
        upsertRecipe(connection, recipe);
        replaceIngredients(connection, recipe);
        connection.commit();
      } catch (SQLException e) {
        connection.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw new RecipeStorageException("Could not save recipe " + recipe.getApiId(), e);
    }
  }

  @Override
  public Recipe getSavedRecipe(String apiId) {
    try (Connection connection = DriverManager.getConnection(url);
         PreparedStatement statement = connection.prepareStatement(SELECT_ONE_RECIPE)) {
      statement.setString(1, apiId);
      try (ResultSet row = statement.executeQuery()) {
        if (!row.next()) {
          return null;
        }
        return readRecipe(connection, row);
      }
    } catch (SQLException e) {
      throw new RecipeStorageException("Could not load recipe " + apiId, e);
    }
  }

  @Override
  public List<Recipe> getSavedRecipes() {
    List<Recipe> recipes = new ArrayList<>();
    try (Connection connection = DriverManager.getConnection(url);
         PreparedStatement statement = connection.prepareStatement(SELECT_ALL_RECIPES);
         ResultSet row = statement.executeQuery()) {
      while (row.next()) {
        recipes.add(readRecipe(connection, row));
      }
    } catch (SQLException e) {
      throw new RecipeStorageException("Could not load saved recipes", e);
    }
    return recipes;
  }

  /** Inserts the recipe row, or updates it if this apiId is already saved. */
  private void upsertRecipe(Connection connection, Recipe recipe) throws SQLException {
    try (PreparedStatement statement = connection.prepareStatement(UPSERT_RECIPE)) {
      statement.setString(1, recipe.getApiId());
      statement.setString(2, recipe.getName());
      statement.setString(3, recipe.getCategory());
      statement.setString(4, recipe.getInstructions());
      statement.setString(5, recipe.getImageUrl());
      statement.setInt(6, recipe.getServings());
      statement.setString(7, recipe.getUserNotes());
      statement.executeUpdate();
    }
  }

  /** Deletes the recipe's old ingredient rows, then inserts its current ones. */
  private void replaceIngredients(Connection connection, Recipe recipe) throws SQLException {
    try (PreparedStatement delete = connection.prepareStatement(DELETE_INGREDIENTS);
         PreparedStatement insert = connection.prepareStatement(INSERT_INGREDIENT)) {
      delete.setString(1, recipe.getApiId());
      delete.executeUpdate();

      List<Ingredient> ingredients = recipe.getIngredients();
      for (int position = 0; position < ingredients.size(); position++) {
        Ingredient ingredient = ingredients.get(position);
        insert.setString(1, recipe.getApiId());
        insert.setInt(2, position);
        insert.setString(3, ingredient.getName());
        insert.setString(4, ingredient.getMeasure());
        insert.executeUpdate();
      }
    }
  }

  /** Builds a Recipe from the ResultSet's current row plus its ingredients. */
  private Recipe readRecipe(Connection connection, ResultSet row) throws SQLException {
    String apiId = row.getString("api_id");
    List<Ingredient> ingredients = loadIngredients(connection, apiId);
    return new Recipe(
        apiId,
        row.getString("name"),
        row.getString("category"),
        ingredients,
        row.getString("instructions"),
        row.getString("image_url"),
        row.getInt("servings"),
        row.getString("user_notes"));
  }

  /** Loads one recipe's ingredients in their saved order. */
  private List<Ingredient> loadIngredients(Connection connection, String apiId)
      throws SQLException {
    List<Ingredient> ingredients = new ArrayList<>();
    try (PreparedStatement statement = connection.prepareStatement(SELECT_INGREDIENTS)) {
      statement.setString(1, apiId);
      try (ResultSet row = statement.executeQuery()) {
        while (row.next()) {
          ingredients.add(new Ingredient(row.getString("name"), row.getString("measure")));
        }
      }
    }
    return ingredients;
  }
}
