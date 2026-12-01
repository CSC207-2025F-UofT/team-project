package data_access;

import entity.MealPlan;
import entity.MealPlanEntry;
import entity.MealType;
import entity.Recipe;
import use_case.add_meal_to_plan.AddMealToPlanDataAccessInterface;
import use_case.add_meal_to_plan.MealPlanStorageException;
import use_case.add_meal_to_plan.SavedRecipeLookup;
import use_case.view_meal_plan.ViewMealPlanDataAccessInterface;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Keeps the weekly plan in a SQLite database, so it is still there after the app
 * restarts. Meant to share one database file with {@link SqliteRecipeDataAccessObject}.
 *
 * <p>Schema:</p>
 * <pre>
 * meal_plan_entries(day TEXT NOT NULL, meal_type TEXT NOT NULL,
 *                   recipe_api_id TEXT NOT NULL, PRIMARY KEY (day, meal_type))
 * </pre>
 *
 * <p>Only the recipe's apiId is stored. Loading the plan looks each recipe up
 * through {@link SavedRecipeLookup}, so the plan always shows the recipe as it
 * is saved now, including the user's edits. A row whose recipe is no longer
 * saved is skipped. The plan is always loaded as the current week.</p>
 *
 * <p>Each method opens its own connection and closes it before returning.</p>
 */
public class SqliteMealPlanDataAccessObject
        implements AddMealToPlanDataAccessInterface, ViewMealPlanDataAccessInterface {

    private static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS meal_plan_entries ("
                    + "day TEXT NOT NULL, "
                    + "meal_type TEXT NOT NULL, "
                    + "recipe_api_id TEXT NOT NULL, "
                    + "PRIMARY KEY (day, meal_type))";

    // The primary key is the slot, so saving into a filled slot replaces its row.
    private static final String UPSERT_ENTRY =
            "INSERT OR REPLACE INTO meal_plan_entries (day, meal_type, recipe_api_id) "
                    + "VALUES (?, ?, ?)";

    private static final String SELECT_ALL_ENTRIES =
            "SELECT day, meal_type, recipe_api_id FROM meal_plan_entries";

    private final String url;
    private final SavedRecipeLookup recipeLookup;

    /**
     * Opens (or creates) the database at the given URL and makes sure the plan
     * table exists.
     *
     * @param url          a JDBC URL such as {@code "jdbc:sqlite:solid_meals.db"}
     * @param recipeLookup where planned recipes are looked up by apiId when loading
     * @throws IllegalStateException if the database cannot be opened
     */
    public SqliteMealPlanDataAccessObject(String url, SavedRecipeLookup recipeLookup) {
        this.url = url;
        this.recipeLookup = recipeLookup;
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not open meal plan database at " + url, e);
        }
    }

    /**
     * Loads the plan for the current week, rebuilding each recipe from the
     * saved collection. Rows whose recipe is no longer saved are skipped.
     *
     * @return the plan; empty if nothing is planned, never null
     * @throws IllegalStateException if the database cannot be read
     */
    @Override
    public MealPlan getMealPlan() {
        MealPlan plan = new MealPlan(LocalDate.now().with(DayOfWeek.MONDAY));
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet row = statement.executeQuery(SELECT_ALL_ENTRIES)) {
            while (row.next()) {
                Recipe recipe = recipeLookup.getSavedRecipe(row.getString("recipe_api_id"));
                if (recipe != null) {
                    plan.addEntry(new MealPlanEntry(DayOfWeek.valueOf(row.getString("day")),
                            MealType.valueOf(row.getString("meal_type")), recipe));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load the meal plan", e);
        }
        return plan;
    }

    /**
     * Stores an entry in its slot, replacing any entry already there.
     *
     * @param entry the entry to store
     * @throws MealPlanStorageException if the entry could not be stored
     */
    @Override
    public void saveEntry(MealPlanEntry entry) throws MealPlanStorageException {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(UPSERT_ENTRY)) {
            statement.setString(1, entry.getDay().name());
            statement.setString(2, entry.getMealType().name());
            statement.setString(3, entry.getRecipe().getApiId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new MealPlanStorageException("Could not save the meal plan entry.", e);
        }
    }
}

