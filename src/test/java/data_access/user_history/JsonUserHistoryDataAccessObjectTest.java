package data_access.user_history;

import data_access.food_bank.InMemoryFoodBankDataAccessObject;
import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.FoodItem;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.PlannedMeal;
import entity.RecordedMeal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import use_case.planned_meal.create_plan.CreatePlanDataAccessException;
import use_case.planned_meal.PlannedMealDataAccessException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests JSON-backed plan and food-log persistence across repository reloads. */
class JsonUserHistoryDataAccessObjectTest {

    private static final LocalDate DATE =
            LocalDate.of(2026, 11, 27);

    @TempDir
    Path tempDir;

    private Path historyFile;
    private InMemoryFoodBankDataAccessObject foodBank;
    private JsonUserHistoryDataAccessObject dao;

    /**
     * Initializes the test dependencies and fixtures.
     *
     * @throws IOException if the operation cannot be completed
     */
    @BeforeEach
    void setUp() throws IOException {

        historyFile = tempDir.resolve("user_history.json");

        foodBank = new InMemoryFoodBankDataAccessObject();

        dao = new JsonUserHistoryDataAccessObject(
                historyFile, foodBank);
    }

    /**
     * Verifies that create portion.
     *
     * @return the resulting food portion
     */
    private FoodPortion createPortion() {

        return new FoodPortion(
                "food-001",
                "Chicken Breast",
                200,
                new NutritionTotals(330, 62, 0, 7.2));
    }

    /**
     * Verifies that create schedule.
     *
     * @return the resulting meal schedule
     */
    private MealSchedule createSchedule() {

        return new MealSchedule(List.of(
                new MealSlot("slot-001", "Breakfast"),
                new MealSlot("slot-002", "Lunch"),
                new MealSlot("slot-003", "Dinner")));
    }

    /**
     * Verifies that create plan.
     *
     * @param date the selected calendar date
     * @return the resulting daily meal plan
     */
    private DailyMealPlan createPlan(LocalDate date) {

        PlannedMeal meal = new PlannedMeal(
                "meal-" + date,
                "slot-001",
                List.of(createPortion()));

        return new DailyMealPlan(
                "plan-" + date,
                date,
                List.of(meal));
    }

    /**
     * Verifies that create log.
     *
     * @param date the selected calendar date
     * @return the resulting daily food log
     */
    private DailyFoodLog createLog(LocalDate date) {

        RecordedMeal meal = new RecordedMeal(
                "recorded-" + date,
                "slot-001",
                date.atTime(9, 30),
                List.of(createPortion()));

        return new DailyFoodLog(
                "log-" + date,
                date,
                List.of(meal));
    }

    /**
     * Verifies that reload.
     *
     * @return the resulting json user history data access object
     * @throws IOException if the operation cannot be completed
     */
    private JsonUserHistoryDataAccessObject reload()
            throws IOException {

        /**
         * Verifies that json user history data access object.
         *
         * @param historyFile the history file
         * @param foodBank the food bank
         * @return the resulting return new
         */
        return new JsonUserHistoryDataAccessObject(
                historyFile, foodBank);
    }

    /**
     * Verifies missing file starts with empty history.
     */
    @Test
    void testMissingFileStartsWithEmptyHistory() {

        assertFalse(dao.existsByDate(DATE));
        assertNull(dao.findPlanByDate(DATE));
        assertNull(dao.findLogByDate(DATE));
        assertNull(dao.findScheduleByPlanId("unknown"));
        assertFalse(Files.exists(historyFile));
    }

    /**
     * Verifies save plan and schedule.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testSavePlanAndSchedule() throws Exception {

        DailyMealPlan plan = createPlan(DATE);

        dao.save(plan, createSchedule());

        assertTrue(dao.existsByDate(DATE));
        assertTrue(Files.exists(historyFile));

        assertEquals(plan.getId(),
                dao.findPlanByDate(DATE).getId());

        assertEquals(3,
                dao.findScheduleByPlanId(plan.getId())
                        .getSlots().size());
    }

    /**
     * Verifies plan survives repository restart.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testPlanSurvivesRepositoryRestart()
            throws Exception {

        dao.save(createPlan(DATE), createSchedule());

        JsonUserHistoryDataAccessObject restored = reload();

        DailyMealPlan plan = restored.findPlanByDate(DATE);

        assertNotNull(plan);
        assertEquals(DATE, plan.getDate());
        assertEquals(1, plan.getPlannedMeals().size());

        assertEquals(330,
                plan.getTotalNutrition().getCalories(),
                0.001);
    }

    /**
     * Verifies schedule survives repository restart.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testScheduleSurvivesRepositoryRestart()
            throws Exception {

        DailyMealPlan plan = createPlan(DATE);

        dao.save(plan, createSchedule());

        MealSchedule restored = reload()
                .findScheduleByPlanId(plan.getId());

        assertNotNull(restored);
        assertEquals(3, restored.getSlots().size());

        assertEquals("Breakfast",
                restored.getSlots().get(0).getName());

        assertEquals("Lunch",
                restored.getSlots().get(1).getName());

        assertEquals("Dinner",
                restored.getSlots().get(2).getName());
    }

    /**
     * Verifies update plan persists changes.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testUpdatePlanPersistsChanges()
            throws Exception {

        dao.save(createPlan(DATE), createSchedule());

        DailyMealPlan updated = dao.findPlanByDate(DATE);

        updated.getPlannedMeals().get(0)
                .addPortion(createPortion());

        dao.saveUpdatedPlan(updated);

        DailyMealPlan restored = reload()
                .findPlanByDate(DATE);

        assertEquals(2,
                restored.getPlannedMeals().get(0)
                        .getPortions().size());

        assertEquals(660,
                restored.getTotalNutrition().getCalories(),
                0.001);
    }

    /**
     * Verifies update plan and schedule persists both.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testUpdatePlanAndSchedulePersistsBoth()
            throws Exception {

        DailyMealPlan plan = createPlan(DATE);

        dao.save(plan, createSchedule());

        MealSchedule schedule = createSchedule();

        schedule.addSlot(
                new MealSlot("slot-004", "Snack"));

        plan.addMeal(new PlannedMeal(
                "snack-meal",
                "slot-004",
                List.of(createPortion())));

        dao.saveUpdatedPlanAndSchedule(plan, schedule);

        JsonUserHistoryDataAccessObject restored = reload();

        assertEquals(4,
                restored.findScheduleByPlanId(plan.getId())
                        .getSlots().size());

        assertEquals(2,
                restored.findPlanByDate(DATE)
                        .getPlannedMeals().size());
    }

    /**
     * Verifies save actual log without plan.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testSaveActualLogWithoutPlan()
            throws Exception {

        dao.saveLog(createLog(DATE));

        assertNull(dao.findPlanByDate(DATE));
        assertFalse(dao.existsByDate(DATE));

        DailyFoodLog log = reload().findLogByDate(DATE);

        assertNotNull(log);
        assertEquals(1, log.getRecordedMeals().size());

        assertEquals(330,
                log.getTotalNutrition().getCalories(),
                0.001);
    }

    /**
     * Verifies plan and actual log coexist.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testPlanAndActualLogCoexist()
            throws Exception {

        dao.save(createPlan(DATE), createSchedule());
        dao.saveLog(createLog(DATE));

        JsonUserHistoryDataAccessObject restored = reload();

        assertNotNull(restored.findPlanByDate(DATE));
        assertNotNull(restored.findLogByDate(DATE));

        assertEquals(330,
                restored.findPlanByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);

        assertEquals(330,
                restored.findLogByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);
    }

    /**
     * Verifies replacing actual log preserves plan.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testReplacingActualLogPreservesPlan()
            throws Exception {

        dao.save(createPlan(DATE), createSchedule());
        dao.saveLog(createLog(DATE));

        DailyFoodLog emptyLog = new DailyFoodLog(
                "log-" + DATE, DATE);

        dao.saveLog(emptyLog);

        JsonUserHistoryDataAccessObject restored = reload();

        assertNotNull(restored.findPlanByDate(DATE));

        assertTrue(restored.findLogByDate(DATE)
                .getRecordedMeals().isEmpty());
    }

    /**
     * Verifies multiple historical dates.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testMultipleHistoricalDates()
            throws Exception {

        for (int index = 0; index < 7; index++) {

            LocalDate date = DATE.plusDays(index);

            dao.save(createPlan(date), createSchedule());
            dao.saveLog(createLog(date));
        }

        JsonUserHistoryDataAccessObject restored = reload();

        for (int index = 0; index < 7; index++) {

            LocalDate date = DATE.plusDays(index);

            assertNotNull(restored.findPlanByDate(date));
            assertNotNull(restored.findLogByDate(date));
        }

        assertNull(restored.findPlanByDate(
                DATE.minusDays(1)));
    }

    /**
     * Verifies duplicate plan is rejected.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testDuplicatePlanIsRejected()
            throws Exception {

        dao.save(createPlan(DATE), createSchedule());

        String original = Files.readString(historyFile);

        assertThrows(CreatePlanDataAccessException.class,
                () -> dao.save(
                        createPlan(DATE), createSchedule()));

        assertEquals(original,
                Files.readString(historyFile));
    }

    /**
     * Verifies unknown plan update is rejected.
     */
    @Test
    void testUnknownPlanUpdateIsRejected() {

        assertThrows(PlannedMealDataAccessException.class,
                () -> dao.saveUpdatedPlan(createPlan(DATE)));

        assertFalse(Files.exists(historyFile));
    }

    /**
     * Verifies plan with missing slot is rejected.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testPlanWithMissingSlotIsRejected()
            throws Exception {

        dao.save(createPlan(DATE), createSchedule());

        String original = Files.readString(historyFile);

        MealSchedule invalidSchedule = new MealSchedule();

        assertThrows(PlannedMealDataAccessException.class,
                () -> dao.saveUpdatedPlanAndSchedule(
                        createPlan(DATE), invalidSchedule));

        assertEquals(original,
                Files.readString(historyFile));
    }

    /**
     * Verifies saved plan is defensively copied.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testSavedPlanIsDefensivelyCopied()
            throws Exception {

        DailyMealPlan original = createPlan(DATE);

        dao.save(original, createSchedule());

        original.getPlannedMeals().get(0)
                .addPortion(createPortion());

        assertEquals(1,
                dao.findPlanByDate(DATE)
                        .getPlannedMeals().get(0)
                        .getPortions().size());
    }

    /**
     * Verifies retrieved plan is defensively copied.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testRetrievedPlanIsDefensivelyCopied()
            throws Exception {

        dao.save(createPlan(DATE), createSchedule());

        DailyMealPlan retrieved = dao.findPlanByDate(DATE);

        retrieved.getPlannedMeals().get(0)
                .addPortion(createPortion());

        assertEquals(1,
                dao.findPlanByDate(DATE)
                        .getPlannedMeals().get(0)
                        .getPortions().size());
    }

    /**
     * Verifies retrieved log is defensively copied.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testRetrievedLogIsDefensivelyCopied()
            throws Exception {

        dao.saveLog(createLog(DATE));

        DailyFoodLog retrieved = dao.findLogByDate(DATE);

        retrieved.getRecordedMeals().get(0)
                .addPortion(createPortion());

        assertEquals(1,
                dao.findLogByDate(DATE)
                        .getRecordedMeals().get(0)
                        .getPortions().size());
    }

    /**
     * Verifies food bank lookup delegation.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testFoodBankLookupDelegation()
            throws Exception {

        FoodItem food = new FoodItem(
                "food-001",
                "Chicken Breast",
                new NutritionTotals(165, 31, 0, 3.6));

        foodBank.addFood(food);

        assertEquals(1, dao.findAllFoods().size());

        assertEquals("Chicken Breast",
                dao.findFoodById("food-001").getName());

        assertNull(dao.findFoodById("unknown"));
    }

    /**
     * Verifies deleting food preserves historical snapshots.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testDeletingFoodPreservesHistoricalSnapshots()
            throws Exception {

        foodBank.addFood(new FoodItem(
                "food-001",
                "Chicken Breast",
                new NutritionTotals(165, 31, 0, 3.6)));

        dao.save(createPlan(DATE), createSchedule());
        dao.saveLog(createLog(DATE));

        foodBank.deleteFood("food-001");

        JsonUserHistoryDataAccessObject restored = reload();

        assertNull(restored.findFoodById("food-001"));

        assertEquals(330,
                restored.findPlanByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);

        assertEquals(330,
                restored.findLogByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);
    }

    /**
     * Verifies failed save does not publish candidate state.
     *
     * @throws Exception if the operation cannot be completed
     */
    @Test
    void testFailedSaveDoesNotPublishCandidateState()
            throws Exception {

        dao.save(createPlan(DATE), createSchedule());

        Path backup = tempDir.resolve("history_backup.json");

        Files.move(historyFile, backup);
        Files.createDirectory(historyFile);
        Files.writeString(
                historyFile.resolve("blocked.txt"),
                "Prevent replacement");

        DailyMealPlan updated = dao.findPlanByDate(DATE);

        updated.getPlannedMeals().get(0)
                .addPortion(createPortion());

        assertThrows(PlannedMealDataAccessException.class,
                () -> dao.saveUpdatedPlan(updated));

        assertEquals(330,
                dao.findPlanByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);

        Files.delete(historyFile.resolve("blocked.txt"));
        Files.delete(historyFile);
        Files.move(backup, historyFile);

        assertEquals(330,
                reload().findPlanByDate(DATE)
                        .getTotalNutrition().getCalories(),
                0.001);
    }

    /**
     * Verifies malformed json is not overwritten.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testMalformedJsonIsNotOverwritten()
            throws IOException {

        String malformed = "{ invalid json";

        Files.writeString(historyFile, malformed);

        assertThrows(IOException.class,
                this::reload);

        assertEquals(malformed,
                Files.readString(historyFile));
    }
}
