package integration;

import app.AppBuilder;
import data_access.food_bank.JsonFoodBankDataAccessObject;
import data_access.user_history.JsonUserHistoryDataAccessObject;
import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.FoodItem;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.PlannedMeal;
import entity.RecordedMeal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the two JSON repositories used by AppBuilder.
 * Uses a temporary directory; never touches real application data.
 */
class JsonPersistenceIntegrationTest {

    @TempDir
    Path tempDir;

    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);
    private static final String FOOD_ID = "food-chicken";
    private static final String PLAN_ID = "plan-dec05";
    private static final String SLOT_ID = "breakfast";

    private JsonFoodBankDataAccessObject openFoodBank() throws IOException {
        return new JsonFoodBankDataAccessObject(
                tempDir.resolve("food_bank.json"));
    }

    private JsonUserHistoryDataAccessObject openHistory(
            JsonFoodBankDataAccessObject bank) throws IOException {

        return new JsonUserHistoryDataAccessObject(
                tempDir.resolve("user_history.json"), bank);
    }

    @Test
    void bothRepositoriesSurviveRestartAndShareFoodLookup()
            throws Exception {

        JsonFoodBankDataAccessObject bank = openFoodBank();
        JsonUserHistoryDataAccessObject history = openHistory(bank);

        bank.addFood(new FoodItem(
                FOOD_ID,
                "Chicken Breast",
                new NutritionTotals(165, 31, 0, 3.6)));

        // Nutrition for a 200 g portion.
        FoodPortion portion = new FoodPortion(
                FOOD_ID,
                "Chicken Breast",
                200,
                new NutritionTotals(330, 62, 0, 7.2));

        MealSchedule schedule = new MealSchedule(
                List.of(new MealSlot(SLOT_ID, "Breakfast")));

        DailyMealPlan plan = new DailyMealPlan(
                PLAN_ID,
                DATE,
                List.of(new PlannedMeal(
                        "meal-breakfast",
                        SLOT_ID,
                        List.of(portion))));

        history.save(plan, schedule);

        assertTrue(Files.exists(
                tempDir.resolve("food_bank.json")));

        assertTrue(Files.exists(
                tempDir.resolve("user_history.json")));

        // Simulate restart by creating fresh repository instances.
        JsonFoodBankDataAccessObject restoredBank = openFoodBank();

        JsonUserHistoryDataAccessObject restoredHistory =
                openHistory(restoredBank);

        assertEquals(
                "Chicken Breast",
                restoredBank.getFoodById(FOOD_ID).getName());

        assertEquals(
                "Chicken Breast",
                restoredHistory.findFoodById(FOOD_ID).getName());

        assertEquals(1, restoredHistory.findAllFoods().size());

        assertEquals(
                "Breakfast",
                restoredHistory.findScheduleByPlanId(PLAN_ID)
                        .getSlots().get(0).getName());

        assertEquals(
                330,
                restoredHistory.findPlanByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);

        assertNotNull(restoredHistory.findPlanByDate(DATE));

        // Verify AppBuilder supports persistent repositories.
        assertNotNull(
                new AppBuilder(restoredBank, restoredHistory));
    }

    @Test
    void deletingFoodDoesNotEraseSavedHistoricalNutrition()
            throws Exception {

        JsonFoodBankDataAccessObject bank = openFoodBank();
        JsonUserHistoryDataAccessObject history = openHistory(bank);

        bank.addFood(new FoodItem(
                FOOD_ID,
                "Chicken Breast",
                new NutritionTotals(165, 31, 0, 3.6)));

        FoodPortion original = new FoodPortion(
                FOOD_ID,
                "Chicken Breast",
                200,
                new NutritionTotals(330, 62, 0, 7.2));

        MealSchedule schedule = new MealSchedule(
                List.of(new MealSlot(SLOT_ID, "Breakfast")));

        DailyMealPlan plan = new DailyMealPlan(
                PLAN_ID,
                DATE,
                List.of(new PlannedMeal(
                        "meal-breakfast",
                        SLOT_ID,
                        List.of(original))));

        history.save(plan, schedule);

        RecordedMeal recorded = new RecordedMeal(
                "recorded-breakfast",
                SLOT_ID,
                DATE.atTime(9, 30),
                List.of(original));

        history.saveLog(new DailyFoodLog(
                "log-dec05",
                DATE,
                List.of(recorded)));

        // Delete the food from the Food Bank.
        bank.deleteFood(FOOD_ID);

        // Reopen both repositories.
        JsonFoodBankDataAccessObject restoredBank = openFoodBank();

        JsonUserHistoryDataAccessObject restoredHistory =
                openHistory(restoredBank);

        // Food is no longer available for new meals.
        assertNull(restoredBank.getFoodById(FOOD_ID));
        assertNull(restoredHistory.findFoodById(FOOD_ID));

        // Historical nutrition remains unchanged.
        assertEquals(
                330,
                restoredHistory.findPlanByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);

        assertEquals(
                330,
                restoredHistory.findLogByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);
    }
}