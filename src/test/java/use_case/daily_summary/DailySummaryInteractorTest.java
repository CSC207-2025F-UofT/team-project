package use_case.daily_summary;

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

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the daily summary use case.
 */
class DailySummaryInteractorTest {

    private static final LocalDate DATE =
            LocalDate.of(2026, 11, 30);

    private static final double DELTA = 0.0001;

    private FakeDataAccess dataAccess;
    private TestPresenter presenter;
    private DailySummaryInteractor interactor;

    private FoodItem chicken;

    /**
     * Initializes the test dependencies and fixtures.
     */
    @BeforeEach
    void setUp() {
        dataAccess = new FakeDataAccess();
        presenter = new TestPresenter();

        interactor = new DailySummaryInteractor(
                dataAccess, presenter);

        chicken = new FoodItem(
                "food-1",
                "Chicken Breast",
                new NutritionTotals(165, 31, 0, 3.6)
        );
    }

    /**
     * Verifies planned and actual meals.
     */
    @Test
    void testPlannedAndActualMeals() {
        createPlan();
        createLog(250);

        interactor.execute(new DailySummaryInputData(DATE));

        assertNotNull(presenter.outputData);
        assertNull(presenter.errorMessage);

        DailySummaryOutputData output = presenter.outputData;

        assertEquals(DATE, output.getDate());
        assertEquals(1, output.getPlannedMeals().size());
        assertEquals(1, output.getActualMeals().size());

        assertNutrition(
                output.getPlannedTotal(),
                330, 62, 0, 7.2);

        assertNutrition(
                output.getActualTotal(),
                412.5, 77.5, 0, 9);

        MealSummaryData meal = output.getPlannedMeals().get(0);
        MealSummaryData actualMeal = output.getActualMeals().get(0);

        assertEquals("Lunch", meal.getSlotName());
        assertEquals(1, meal.getPlannedPortions().size());
        assertEquals(1, actualMeal.getActualPortions().size());

        assertEquals(330,
                meal.getPlannedTotal().getCalories(), DELTA);

        assertEquals(412.5,
                actualMeal.getActualTotal().getCalories(), DELTA);
    }

    /**
     * Verifies planned meals only.
     */
    @Test
    void testPlannedMealsOnly() {
        createPlan();

        interactor.execute(new DailySummaryInputData(DATE));

        assertNotNull(presenter.outputData);
        assertNull(presenter.errorMessage);

        assertEquals(330,
                presenter.outputData.getPlannedTotal()
                        .getCalories(), DELTA);

        assertNutrition(
                presenter.outputData.getActualTotal(),
                0, 0, 0, 0);

        assertEquals(1, presenter.outputData.getPlannedMeals().size());
        assertTrue(presenter.outputData.getActualMeals().isEmpty());
    }

    /**
     * Verifies actual meals only.
     */
    @Test
    void testActualMealsOnly() {
        createLog(250);

        interactor.execute(new DailySummaryInputData(DATE));

        assertNotNull(presenter.outputData);
        assertNull(presenter.errorMessage);

        assertNutrition(
                presenter.outputData.getPlannedTotal(),
                0, 0, 0, 0);

        assertEquals(412.5,
                presenter.outputData.getActualTotal()
                        .getCalories(), DELTA);

        assertEquals(1,
                presenter.outputData.getActualMeals().size());
        assertTrue(presenter.outputData.getPlannedMeals().isEmpty());

        MealSummaryData meal =
                presenter.outputData.getActualMeals().get(0);

        assertTrue(meal.getPlannedPortions().isEmpty());
    }

    /**
     * Verifies no records.
     */
    @Test
    void testNoRecords() {
        interactor.execute(new DailySummaryInputData(DATE));

        assertNotNull(presenter.outputData);
        assertNull(presenter.errorMessage);

        assertTrue(
                presenter.outputData.getPlannedMeals().isEmpty());
        assertTrue(presenter.outputData.getActualMeals().isEmpty());

        assertNutrition(
                presenter.outputData.getPlannedTotal(),
                0, 0, 0, 0);

        assertNutrition(
                presenter.outputData.getActualTotal(),
                0, 0, 0, 0);
    }

    /**
     * Verifies multiple recorded meals in same slot.
     */
    @Test
    void testMultipleRecordedMealsInSameSlot() {
        createPlan();
        createLog(100);

        RecordedMeal secondMeal = new RecordedMeal(
                "recorded-2",
                "slot-1",
                DATE.atTime(13, 0)
        );

        secondMeal.addPortion(FoodPortion.from(chicken, 150));
        dataAccess.log.addMeal(secondMeal);

        interactor.execute(new DailySummaryInputData(DATE));

        assertNotNull(presenter.outputData);
        assertNull(presenter.errorMessage);

        assertEquals(1,
                presenter.outputData.getActualMeals().size());

        MealSummaryData meal =
                presenter.outputData.getActualMeals().get(0);

        assertEquals(2, meal.getActualPortions().size());

        assertNutrition(
                meal.getActualTotal(),
                412.5, 77.5, 0, 9);
    }

    /**
     * Verifies planned and actual slots have independent names and membership.
     */
    @Test
    void testPlannedAndActualSlotsHaveIndependentNamesAndMembership() {
        createPlan();
        RecordedMeal dinner = new RecordedMeal(
                "recorded-1", "slot-1", DATE.atTime(18, 0));
        dinner.addPortion(FoodPortion.from(chicken, 100));
        dataAccess.log = new DailyFoodLog("log-1", DATE,
                java.util.List.of(new MealSlot("slot-1", "Dinner"),
                        new MealSlot("actual-empty", "Snack")),
                java.util.List.of(dinner));

        interactor.execute(new DailySummaryInputData(DATE));

        DailySummaryOutputData output = presenter.outputData;
        assertNotNull(output);
        assertEquals(1, output.getPlannedMeals().size());
        assertEquals("Lunch", output.getPlannedMeals().get(0).getSlotName());
        assertEquals(2, output.getActualMeals().size());
        assertEquals("Dinner", output.getActualMeals().get(0).getSlotName());
        assertEquals(1, output.getActualMeals().get(0).getActualPortions().size());
        assertEquals("Snack", output.getActualMeals().get(1).getSlotName());
        assertTrue(output.getActualMeals().get(1).getActualPortions().isEmpty());
    }

    /**
     * Verifies invalid date.
     */
    @Test
    void testInvalidDate() {
        interactor.execute(new DailySummaryInputData(null));

        assertNull(presenter.outputData);
        assertNotNull(presenter.errorMessage);
    }

    /**
     * Verifies null input.
     */
    @Test
    void testNullInput() {
        interactor.execute(null);

        assertNull(presenter.outputData);
        assertNotNull(presenter.errorMessage);
    }

    /**
     * Verifies read only requirement.
     */
    @Test
    void testReadOnlyRequirement() {
        createPlan();
        createLog(250);

        interactor.execute(new DailySummaryInputData(DATE));

        assertNotNull(presenter.outputData);

        assertEquals(1, dataAccess.plan.getPlannedMeals().size());
        assertEquals(1, dataAccess.log.getRecordedMeals().size());

        assertNutrition(
                dataAccess.plan.getTotalNutrition(),
                330, 62, 0, 7.2);

        assertNutrition(
                dataAccess.log.getTotalNutrition(),
                412.5, 77.5, 0, 9);

        assertEquals(1,
                dataAccess.plan.getPlannedMeals()
                        .get(0).getPortions().size());

        assertEquals(1,
                dataAccess.log.getRecordedMeals()
                        .get(0).getPortions().size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> presenter.outputData.getPlannedMeals().clear()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> presenter.outputData.getPlannedMeals()
                        .get(0).getPlannedPortions().clear()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> presenter.outputData.getActualMeals().clear()
        );
    }

    /**
     * Verifies data access failure.
     */
    @Test
    void testDataAccessFailure() {
        dataAccess.shouldFail = true;

        interactor.execute(new DailySummaryInputData(DATE));

        assertNull(presenter.outputData);
        assertNotNull(presenter.errorMessage);
    }

    /**
     * Creates a meal plan containing 200 grams of chicken.
     */
    private void createPlan() {
        dataAccess.plan = new DailyMealPlan("plan-1", DATE);

        dataAccess.schedule = new MealSchedule();
        dataAccess.schedule.addSlot(
                new MealSlot("slot-1", "Lunch"));

        PlannedMeal meal = new PlannedMeal(
                "planned-1", "slot-1");

        meal.addPortion(FoodPortion.from(chicken, 200));

        dataAccess.plan.addMeal(meal);
    }

    /**
     * Creates a recorded meal with the specified food quantity.
     */
    private void createLog(double grams) {
        dataAccess.log = new DailyFoodLog("log-1", DATE);

        RecordedMeal meal = new RecordedMeal(
                "recorded-1",
                "slot-1",
                DATE.atTime(12, 0)
        );

        meal.addPortion(FoodPortion.from(chicken, grams));

        dataAccess.log.addMeal(meal);
    }

    /**
     * Verifies all four nutritional values.
     */
    private void assertNutrition(
            NutritionTotals nutrition,
            double calories,
            double protein,
            double carbs,
            double fat) {

        assertEquals(calories, nutrition.getCalories(), DELTA);
        assertEquals(protein, nutrition.getProtein(), DELTA);
        assertEquals(carbs, nutrition.getCarbs(), DELTA);
        assertEquals(fat, nutrition.getFat(), DELTA);
    }

    /**
     * Provides controlled data without using the production DAO.
     */
    private static class FakeDataAccess
            implements DailySummaryDataAccessInterface {

        private DailyMealPlan plan;
        private DailyFoodLog log;
        private MealSchedule schedule;
        private boolean shouldFail;

        /**
         * Retrieves the meal plan for the specified date.
         *
         * @param date the selected calendar date
         * @return the resulting daily meal plan
         */
        @Override
        public DailyMealPlan findPlanByDate(LocalDate date) {
            if (shouldFail) {
                throw new IllegalStateException(
                        "Data access failure.");
            }

            if (plan != null && plan.getDate().equals(date)) {
                return plan;
            }

            return null;
        }

        /**
         * Retrieves the actual food log for the specified date.
         *
         * @param date the selected calendar date
         * @return the resulting daily food log
         */
        @Override
        public DailyFoodLog findLogByDate(LocalDate date) {
            if (log != null && log.getDate().equals(date)) {
                return log;
            }

            return null;
        }

        /**
         * Retrieves the schedule associated with a meal plan.
         *
         * @param planId the meal plan identifier
         * @return the resulting meal schedule
         */
        @Override
        public MealSchedule findScheduleByPlanId(String planId) {
            if (plan != null && plan.getId().equals(planId)) {
                return schedule;
            }

            return null;
        }
    }

    /**
     * Captures the interactor output for verification.
     */
    private static class TestPresenter
            implements DailySummaryOutputBoundary {

        private DailySummaryOutputData outputData;
        private String errorMessage;

        /**
         * Publishes the successful use case result.
         *
         * @param outputData the use case result
         */
        @Override
        public void prepareSuccessView(
                DailySummaryOutputData outputData) {

            this.outputData = outputData;
        }

        /**
         * Publishes an error message for an unsuccessful request.
         *
         * @param errorMessage the error message to display
         */
        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
