package data_access;

import entity.Ingredient;
import entity.MealPlan;
import entity.MealPlanEntry;
import entity.MealType;
import entity.Recipe;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.add_meal_to_plan.MealPlanStorageException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SqliteMealPlanDataAccessObject}. Each test uses a fresh
 * database file in its own temporary folder, shared with a real
 * {@link SqliteRecipeDataAccessObject} the way the app runs.
 */
class SqliteMealPlanDataAccessObjectTest {

    @TempDir
    Path tempDir;

    private final Recipe pancakes = new Recipe("52854", "Pancakes", "Dessert",
            List.of(new Ingredient("flour", "100g")), "Fry them.", "");
    private final Recipe penne = new Recipe("52771", "Penne", "Vegetarian",
            List.of(new Ingredient("penne rigate", "1 pound")), "Boil the pasta.", "");

    private String databaseUrl() {
        return "jdbc:sqlite:" + tempDir.resolve("test.db");
    }

    private SqliteRecipeDataAccessObject savedRecipes() {
        SqliteRecipeDataAccessObject recipes = new SqliteRecipeDataAccessObject(databaseUrl());
        recipes.save(pancakes);
        recipes.save(penne);
        return recipes;
    }

    private SqliteMealPlanDataAccessObject plans() {
        return new SqliteMealPlanDataAccessObject(databaseUrl(), savedRecipes());
    }

    @Test
    void newDatabaseHasAnEmptyPlan() {
        assertTrue(plans().getMealPlan().getEntries().isEmpty());
    }

    @Test
    void entryIsKeptAfterRestart() throws MealPlanStorageException {
        plans().saveEntry(new MealPlanEntry(DayOfWeek.MONDAY, MealType.DINNER, pancakes));

        // New DAOs on the same file, like the next time the app starts.
        MealPlan reloaded = new SqliteMealPlanDataAccessObject(databaseUrl(),
                new SqliteRecipeDataAccessObject(databaseUrl())).getMealPlan();

        assertEquals(1, reloaded.getEntries().size());
        assertEquals("Pancakes",
                reloaded.getEntry(DayOfWeek.MONDAY, MealType.DINNER).getRecipe().getName());
    }

    @Test
    void savingIntoAFilledSlotReplacesIt() throws MealPlanStorageException {
        SqliteMealPlanDataAccessObject plans = plans();
        plans.saveEntry(new MealPlanEntry(DayOfWeek.MONDAY, MealType.DINNER, pancakes));

        plans.saveEntry(new MealPlanEntry(DayOfWeek.MONDAY, MealType.DINNER, penne));

        MealPlan plan = plans.getMealPlan();
        assertEquals(1, plan.getEntries().size());
        assertEquals("Penne",
                plan.getEntry(DayOfWeek.MONDAY, MealType.DINNER).getRecipe().getName());
    }

    @Test
    void editedRecipeShowsInThePlan() throws MealPlanStorageException {
        SqliteRecipeDataAccessObject recipes = savedRecipes();
        SqliteMealPlanDataAccessObject plans =
                new SqliteMealPlanDataAccessObject(databaseUrl(), recipes);
        plans.saveEntry(new MealPlanEntry(DayOfWeek.FRIDAY, MealType.LUNCH, pancakes));

        Recipe edited = recipes.getSavedRecipe("52854");
        edited.updateNotes("Add blueberries");
        recipes.save(edited);

        Recipe planned = plans.getMealPlan().getEntry(DayOfWeek.FRIDAY, MealType.LUNCH).getRecipe();
        assertEquals("Add blueberries", planned.getUserNotes());
    }

    @Test
    void entryWhoseRecipeIsNotSavedIsSkipped() throws MealPlanStorageException {
        plans().saveEntry(new MealPlanEntry(DayOfWeek.MONDAY, MealType.DINNER, pancakes));

        MealPlan reloaded = new SqliteMealPlanDataAccessObject(databaseUrl(),
                new InMemoryRecipeDataAccessObject()).getMealPlan();

        assertTrue(reloaded.getEntries().isEmpty());
    }

    @Test
    void storageFailureIsReported() throws Exception {
        SqliteMealPlanDataAccessObject plans = plans();
        Path databaseFile = tempDir.resolve("test.db");
        Files.delete(databaseFile);
        Files.createDirectory(databaseFile);

        assertThrows(MealPlanStorageException.class, () -> plans.saveEntry(
                new MealPlanEntry(DayOfWeek.MONDAY, MealType.DINNER, pancakes)));
    }
}

