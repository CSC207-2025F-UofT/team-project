package integration;

import app.DemoDataInitializer;
import app.Main;
import data_access.JsonFoodDataAccessObject;
import data_access.JsonUserHistoryDataAccessObject;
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

import com.google.gson.JsonParser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the real presentation dataset using production repositories.
 */
class DemoDatasetIntegrationTest {

    private static final Path DEMO_DIRECTORY = Path.of("demo");

    private static final LocalDate FIRST_DATE =
            LocalDate.of(2026, 11, 22);

    private static final LocalDate LAST_DATE =
            LocalDate.of(2026, 12, 6);

    @TempDir
    Path directory;

    @Test
    void realDatasetLoadsThroughProductionRepositories()
            throws Exception {

        Path dataDirectory = directory.resolve("data");

        Main.initializeDemoIfRequested(
                new String[]{"--demo"},
                DEMO_DIRECTORY,
                dataDirectory);

        JsonFoodDataAccessObject foodBank =
                new JsonFoodDataAccessObject(
                        dataDirectory.resolve("food_bank.json"));

        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(
                        dataDirectory.resolve("user_history.json"),
                        foodBank);

        assertEquals(50, history.findAllFoods().size());

        assertEquals(15, JsonParser.parseString(
                Files.readString(
                        dataDirectory.resolve("user_history.json")))
                .getAsJsonObject()
                .getAsJsonArray("days").size());

        int loadedDays = 0;

        for (LocalDate date = FIRST_DATE;
                !date.isAfter(LAST_DATE);
                date = date.plusDays(1)) {

            DailyMealPlan plan = history.findPlanByDate(date);
            DailyFoodLog log = history.findLogByDate(date);

            assertNotNull(plan, "Missing plan: " + date);
            assertNotNull(log, "Missing actual log: " + date);

            assertFalse(plan.getPlannedMeals().isEmpty());
            assertFalse(log.getRecordedMeals().isEmpty());

            MealSchedule schedule =
                    history.findScheduleByPlanId(plan.getId());

            assertNotNull(schedule);
            assertFalse(schedule.getSlots().isEmpty());

            Set<String> plannedSlotIds = schedule.getSlots()
                    .stream()
                    .map(MealSlot::getId)
                    .collect(Collectors.toSet());

            Set<String> actualSlotIds = log.getActualSlots()
                    .stream()
                    .map(MealSlot::getId)
                    .collect(Collectors.toSet());

            for (PlannedMeal meal : plan.getPlannedMeals()) {
                assertTrue(plannedSlotIds.contains(
                        meal.getMealSlotId()));

                verifyPortions(meal.getPortions(), history);
            }

            for (RecordedMeal meal : log.getRecordedMeals()) {
                assertTrue(actualSlotIds.contains(
                        meal.getMealSlotId()));

                verifyPortions(meal.getPortions(), history);
            }

            verifyNutrition(plan.getTotalNutrition());
            verifyNutrition(log.getTotalNutrition());

            assertTrue(plan.getTotalNutrition().getCalories() > 0);
            assertTrue(log.getTotalNutrition().getCalories() > 0);

            loadedDays++;
        }

        assertEquals(15, loadedDays);

        assertNull(history.findPlanByDate(
                FIRST_DATE.minusDays(1)));

        assertNull(history.findPlanByDate(
                LAST_DATE.plusDays(1)));

        assertNull(history.findLogByDate(
                FIRST_DATE.minusDays(1)));

        assertNull(history.findLogByDate(
                LAST_DATE.plusDays(1)));
    }

    @Test
    void normalStartupWorksWithoutDemoResources()
            throws Exception {

        Path missingDemo = directory.resolve("missing-demo");
        Path dataDirectory = directory.resolve("normal-data");

        Main.initializeDemoIfRequested(
                new String[0],
                missingDemo,
                dataDirectory);

        JsonFoodDataAccessObject foodBank =
                new JsonFoodDataAccessObject(
                        dataDirectory.resolve("food_bank.json"));

        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(
                        dataDirectory.resolve("user_history.json"),
                        foodBank);

        assertTrue(history.findAllFoods().isEmpty());
        assertNull(history.findPlanByDate(FIRST_DATE));
        assertNull(history.findLogByDate(FIRST_DATE));
        assertFalse(Files.exists(missingDemo));
    }

    @Test
    void userChangesSurviveRestartWithoutChangingDemoTemplates()
            throws Exception {

        Path dataDirectory = directory.resolve("data");

        byte[] originalFoodTemplate = Files.readAllBytes(
                DEMO_DIRECTORY.resolve("food_bank_sample.json"));

        byte[] originalHistoryTemplate = Files.readAllBytes(
                DEMO_DIRECTORY.resolve("user_history_sample.json"));

        DemoDataInitializer.initialize(
                DEMO_DIRECTORY, dataDirectory);

        Path foodFile = dataDirectory.resolve("food_bank.json");
        Path historyFile = dataDirectory.resolve("user_history.json");

        JsonFoodDataAccessObject foodBank =
                new JsonFoodDataAccessObject(foodFile);

        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(
                        historyFile, foodBank);

        FoodItem newFood = new FoodItem(
                "demo-integration-test-food",
                "Integration Test Food",
                new NutritionTotals(100, 10, 10, 2));

        foodBank.addFood(newFood);

        DailyMealPlan plan = history.findPlanByDate(FIRST_DATE);
        PlannedMeal meal = plan.getPlannedMeals().get(0);

        int originalPortionCount = meal.getPortions().size();

        double originalCalories =
                plan.getTotalNutrition().getCalories();

        meal.addPortion(FoodPortion.from(newFood, 100));

        history.saveUpdatedPlan(plan);

        byte[] savedFood = Files.readAllBytes(foodFile);
        byte[] savedHistory = Files.readAllBytes(historyFile);

        Main.initializeDemoIfRequested(
                new String[]{"--demo"},
                DEMO_DIRECTORY,
                dataDirectory);

        assertArrayEquals(savedFood, Files.readAllBytes(foodFile));
        assertArrayEquals(savedHistory, Files.readAllBytes(historyFile));

        JsonFoodDataAccessObject restoredFoodBank =
                new JsonFoodDataAccessObject(foodFile);

        JsonUserHistoryDataAccessObject restoredHistory =
                new JsonUserHistoryDataAccessObject(
                        historyFile, restoredFoodBank);

        assertEquals(51, restoredHistory.findAllFoods().size());

        assertNotNull(restoredHistory.findFoodById(
                "demo-integration-test-food"));

        DailyMealPlan restoredPlan =
                restoredHistory.findPlanByDate(FIRST_DATE);

        assertEquals(originalPortionCount + 1,
                restoredPlan.getPlannedMeals().get(0)
                        .getPortions().size());

        assertEquals(originalCalories + 100,
                restoredPlan.getTotalNutrition().getCalories(),
                0.001);

        assertArrayEquals(originalFoodTemplate,
                Files.readAllBytes(DEMO_DIRECTORY.resolve(
                        "food_bank_sample.json")));

        assertArrayEquals(originalHistoryTemplate,
                Files.readAllBytes(DEMO_DIRECTORY.resolve(
                        "user_history_sample.json")));
    }

    private static void verifyPortions(
            List<FoodPortion> portions,
            JsonUserHistoryDataAccessObject history)
            throws use_case.edit_meal.PlannedMealDataAccessException {

        assertFalse(portions.isEmpty());

        for (FoodPortion portion : portions) {
            FoodItem food = history.findFoodById(
                    portion.getFoodId());

            assertNotNull(food,
                    "Unknown food ID: " + portion.getFoodId());

            assertEquals(food.getName(), portion.getFoodName());

            assertTrue(Double.isFinite(
                    portion.getQuantityGrams()));

            assertTrue(portion.getQuantityGrams() > 0);

            verifyNutrition(portion.getNutrition());

            FoodPortion expected = FoodPortion.from(
                    food, portion.getQuantityGrams());

            assertEquals(expected.getNutrition().getCalories(),
                    portion.getNutrition().getCalories(), 0.001);

            assertEquals(expected.getNutrition().getProtein(),
                    portion.getNutrition().getProtein(), 0.001);

            assertEquals(expected.getNutrition().getCarbs(),
                    portion.getNutrition().getCarbs(), 0.001);

            assertEquals(expected.getNutrition().getFat(),
                    portion.getNutrition().getFat(), 0.001);
        }
    }

    private static void verifyNutrition(NutritionTotals nutrition) {
        assertNotNull(nutrition);

        double[] values = {
            nutrition.getCalories(),
            nutrition.getProtein(),
            nutrition.getCarbs(),
            nutrition.getFat()
        };

        for (double value : values) {
            assertTrue(Double.isFinite(value));
            assertTrue(value >= 0);
        }
    }
}
