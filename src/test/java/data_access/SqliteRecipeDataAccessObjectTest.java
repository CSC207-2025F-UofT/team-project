package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Ingredient;
import entity.Recipe;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.edit_saved_recipe.EditSavedRecipeDataAccessInterface;
import use_case.view_recipe_details.ViewRecipeDetailsDataAccessInterface;

/**
 * Tests for {@link SqliteRecipeDataAccessObject}. Each test gets its own empty database file in a
 * fresh temporary folder, so tests never share data.
 */
class SqliteRecipeDataAccessObjectTest {

  /** JUnit creates a new empty folder for each test and deletes it afterward. */
  @TempDir Path tempDir;

  @Test
  void emptyDatabaseHasNoSavedRecipes() {
    // Arrange: a DAO on a brand-new database file
    SqliteRecipeDataAccessObject dataAccess = new SqliteRecipeDataAccessObject(databaseUrl());

    // Act: ask for all saved recipes
    List<Recipe> saved = dataAccess.getSavedRecipes();

    // Assert: the list is not null and is empty
    assertNotNull(saved);
    assertTrue(saved.isEmpty());
  }

  @Test
  void savedRecipeExistsAfterSave() {
    // Arrange: a DAO and one recipe
    SqliteRecipeDataAccessObject dataAccess = new SqliteRecipeDataAccessObject(databaseUrl());
    Recipe recipe = recipe("52772", "Chicken Teriyaki");

    // Act: save the recipe
    dataAccess.save(recipe);

    // Assert: its apiId exists, an unknown apiId does not
    assertTrue(dataAccess.existsByApiId("52772"));
    assertFalse(dataAccess.existsByApiId("99999"));
  }

  @Test
  void savedRecipeLoadsWithEveryField() {
    // Arrange: a recipe built with the 8-argument constructor:
    //   servings other than 1, real notes, and an ingredient with a blank measure
    List<Ingredient> ingredients = new ArrayList<>();
    ingredients.add(new Ingredient("Chicken Breast", "1kg"));
    ingredients.add(new Ingredient("Soy Sauce", "3/4 cup"));
    ingredients.add(new Ingredient("Salt", null));
    Recipe recipe =
        new Recipe(
            "52772",
            "Chicken Teriyaki",
            "Chicken",
            ingredients,
            "Cook for 5 years.",
            "example.com",
            4,
            "Love this");

    // Act: save it, then load it back by apiId
    SqliteRecipeDataAccessObject dataAccess = new SqliteRecipeDataAccessObject(databaseUrl());
    dataAccess.save(recipe);
    Recipe loaded = dataAccess.getSavedRecipe("52772");

    // Assert: same content, ingredients in the same order, blank measure is ""
    assertSameContent(recipe, loaded);
    assertEquals("", loaded.getIngredients().get(2).getMeasure());
  }

  @Test
  void getSavedRecipeReturnsNullWhenMissing() {
    // Arrange: a DAO on a brand-new database file
    SqliteRecipeDataAccessObject dataAccess = new SqliteRecipeDataAccessObject(databaseUrl());

    // Act: look up an apiId that was never saved
    Recipe found = dataAccess.getSavedRecipe("99999");

    // Assert: the result is null
    assertNull(found);
  }

  @Test
  void savedRecipesKeepSaveOrder() {
    // Arrange: three recipes whose apiIds are NOT in sorted order
    SqliteRecipeDataAccessObject dataAccess = new SqliteRecipeDataAccessObject(databaseUrl());
    Recipe first = recipe("3", "Beef Stew");
    Recipe second = recipe("1", "Apple Pie");
    Recipe third = recipe("2", "Caesar Salad");

    // Act: save them one by one, then load all
    dataAccess.save(first);
    dataAccess.save(second);
    dataAccess.save(third);
    List<Recipe> saved = dataAccess.getSavedRecipes();

    // Assert: the list comes back in the order they were saved
    assertEquals(3, saved.size());
    assertSameContent(first, saved.get(0));
    assertSameContent(second, saved.get(1));
    assertSameContent(third, saved.get(2));
  }

  @Test
  void resavingUpdatesInPlace() {
    // Arrange: save recipe A, then recipe B
    SqliteRecipeDataAccessObject dataAccess = new SqliteRecipeDataAccessObject(databaseUrl());
    Recipe recipeA = recipe("52772", "Chicken Teriyaki");
    Recipe recipeB = recipe("52771", "Beef Stew");
    dataAccess.save(recipeA);
    dataAccess.save(recipeB);

    // Act: change A (notes, servings, one ingredient) and save it again
    recipeA.updateNotes("Less soy sauce");
    recipeA.setServings(3);
    recipeA.replaceIngredientAt(1, new Ingredient("Tamari", "1/2 cup"));
    dataAccess.save(recipeA);
    List<Recipe> saved = dataAccess.getSavedRecipes();

    // Assert: still two recipes, A is still first, A has the changes,
    //   and A's ingredient count did not grow
    assertEquals(2, saved.size());
    assertSameContent(recipeA, saved.get(0));
    assertEquals(2, saved.get(0).getIngredients().size());
    assertEquals("52771", saved.get(1).getApiId());
  }

  @Test
  void dataSurvivesNewInstance() {
    // Arrange: save a recipe with one DAO
    SqliteRecipeDataAccessObject firstDataAccess = new SqliteRecipeDataAccessObject(databaseUrl());
    Recipe recipe = recipe("52772", "Chicken Teriyaki");
    firstDataAccess.save(recipe);

    // Act: make a second DAO on the same database URL and load the recipe
    SqliteRecipeDataAccessObject secondDataAccess = new SqliteRecipeDataAccessObject(databaseUrl());
    Recipe loaded = secondDataAccess.getSavedRecipe("52772");

    // Assert: the second DAO sees the same content
    assertSameContent(recipe, loaded);
  }

  /**
   * Edit Saved Recipe goes through {@link EditSavedRecipeDataAccessInterface}. An edit saved that
   * way must still be there for a new DAO on the same file.
   */
  @Test
  void editedRecipePersistsThroughEditInterface() {
    // Arrange: save a recipe through the edit interface
    EditSavedRecipeDataAccessInterface dataAccess = new SqliteRecipeDataAccessObject(databaseUrl());
    dataAccess.save(recipe("52772", "Chicken Teriyaki"));

    // Act: load it, change servings, notes and the second ingredient, save it
    Recipe editing = dataAccess.getSavedRecipe("52772");
    editing.setServings(4);
    editing.updateNotes("Less soy sauce");
    editing.replaceIngredientAt(1, new Ingredient("Tamari", "1/2 cup"));
    dataAccess.save(editing);

    // Assert: a new DAO on the same file sees all three changes
    Recipe reloaded = new SqliteRecipeDataAccessObject(databaseUrl()).getSavedRecipe("52772");
    assertNotNull(reloaded);
    assertEquals(4, reloaded.getServings());
    assertEquals("Less soy sauce", reloaded.getUserNotes());
    assertEquals(new Ingredient("Tamari", "1/2 cup"), reloaded.getIngredients().get(1));
    assertEquals(2, reloaded.getIngredients().size());
  }

  /**
   * View Recipe Details goes through {@link ViewRecipeDetailsDataAccessInterface}. A recipe saved
   * to the file must load through that interface with its servings, notes and ingredients.
   */
  @Test
  void savedRecipeLoadsThroughViewDetailsInterface() {
    // Arrange: save a recipe with servings, notes and ingredients set
    List<Ingredient> ingredients = new ArrayList<>();
    ingredients.add(new Ingredient("Chicken Breast", "1kg"));
    ingredients.add(new Ingredient("Soy Sauce", "3/4 cup"));
    Recipe recipe =
        new Recipe(
            "52772",
            "Chicken Teriyaki",
            "Chicken",
            ingredients,
            "Cook it.",
            "example.com",
            4,
            "Love this");
    SqliteRecipeDataAccessObject sqliteDataAccess = new SqliteRecipeDataAccessObject(databaseUrl());
    sqliteDataAccess.save(recipe);
    ViewRecipeDetailsDataAccessInterface dataAccess = sqliteDataAccess;

    // Act: look it up through the details interface
    Recipe found = dataAccess.getSavedRecipe("52772");

    // Assert: name, servings, notes and ingredients came back
    assertNotNull(found);
    assertEquals("Chicken Teriyaki", found.getName());
    assertEquals(4, found.getServings());
    assertEquals("Love this", found.getUserNotes());
    assertEquals(ingredients, found.getIngredients());
  }

  @Test
  void viewDetailsInterfaceReturnsNullWhenNotSaved() {
    // Arrange: a details interface on a brand-new database file
    ViewRecipeDetailsDataAccessInterface dataAccess =
        new SqliteRecipeDataAccessObject(databaseUrl());

    // Act: look up an apiId that was never saved
    Recipe found = dataAccess.getSavedRecipe("99999");

    // Assert: the result is null
    assertNull(found);
  }

  @Test
  void unusableDatabaseThrowsRecipeStorageException() {
    // Arrange: a URL that points into a folder that does not exist
    String badUrl = "jdbc:sqlite:" + tempDir.resolve("missing").resolve("recipes.db");

    // Act + Assert: creating the DAO throws RecipeStorageException
    assertThrows(RecipeStorageException.class, () -> new SqliteRecipeDataAccessObject(badUrl));
  }

  /** Returns a JDBC URL for a database file inside this test's temp folder. */
  private String databaseUrl() {
    return "jdbc:sqlite:" + tempDir.resolve("recipes.db");
  }

  /** Builds a fresh-from-the-API recipe with two ingredients. */
  private static Recipe recipe(String apiId, String name) {
    List<Ingredient> ingredients = new ArrayList<>();
    ingredients.add(new Ingredient("Chicken", "1 lb"));
    ingredients.add(new Ingredient("Soy Sauce", "3/4 cup"));
    return new Recipe(
        apiId, name, "Chicken", ingredients, "Cook it.", "https://example.com/" + apiId + ".jpg");
  }

  /**
   * Checks every field, because Recipe has no equals on purpose. Ingredient does have equals, so
   * the list comparison also checks order.
   */
  private static void assertSameContent(Recipe expected, Recipe actual) {
    assertNotNull(actual);
    assertEquals(expected.getApiId(), actual.getApiId());
    assertEquals(expected.getName(), actual.getName());
    assertEquals(expected.getCategory(), actual.getCategory());
    assertEquals(expected.getIngredients(), actual.getIngredients());
    assertEquals(expected.getInstructions(), actual.getInstructions());
    assertEquals(expected.getImageUrl(), actual.getImageUrl());
    assertEquals(expected.getServings(), actual.getServings());
    assertEquals(expected.getUserNotes(), actual.getUserNotes());
  }
}
