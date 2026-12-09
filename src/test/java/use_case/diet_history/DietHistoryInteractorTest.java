package use_case.diet_history;

import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.FoodPortion;
import entity.NutritionTotals;
import interface_adapter.diet_history.DietHistoryPresenter;
import interface_adapter.diet_history.DietHistoryViewModel;
import interface_adapter.diet_history.DietHistoryViewModel.Nutrient;
import entity.PlannedMeal;
import entity.RecordedMeal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests weekly diet history retrieval and nutritional calculations.
 */
class DietHistoryInteractorTest {

    private static final LocalDate TODAY =
            LocalDate.of(2026, 12, 6);

    private static final LocalDate LAST_WEEK =
            LocalDate.of(2026, 11, 29);

    private static final double DELTA = 0.000001;

    private FakeRepository repository;
    private TestPresenter presenter;
    private DietHistoryInteractor interactor;

    /**
     * Initializes the test dependencies and fixtures.
     */
    @BeforeEach
    void setUp() {
        repository = new FakeRepository();
        presenter = new TestPresenter();

        Clock clock = Clock.fixed(
                Instant.parse("2026-12-06T12:00:00Z"),
                ZoneOffset.UTC);

        interactor = new DietHistoryInteractor(
                repository, presenter, clock);
    }

    /**
     * Verifies empty week.
     */
    @Test
    void testEmptyWeek() {
        execute(LAST_WEEK);

        assertNotNull(presenter.result);
        assertNull(presenter.error);
        assertEquals(7, presenter.result.getDailyRecords().size());

        assertNull(presenter.result.getAveragePlannedCalories());
        assertNull(presenter.result.getAverageActualCalories());
        assertNull(presenter.result.getCalorieIntakePercentage());

        for (DailyNutritionHistoryData record :
                presenter.result.getDailyRecords()) {
            assertFalse(record.hasPlannedData());
            assertFalse(record.hasActualData());
        }
    }

    /**
     * Verifies sunday to saturday order.
     */
    @Test
    void testSundayToSaturdayOrder() {
        execute(LAST_WEEK);

        assertEquals(LAST_WEEK, presenter.result.getWeekStart());
        assertEquals(LAST_WEEK.plusDays(6),
                presenter.result.getWeekEnd());

        for (int day = 0; day < 7; day++) {
            assertEquals(
                    LAST_WEEK.plusDays(day),
                    presenter.result.getDailyRecords().get(day).getDate());
        }
    }

    /**
     * Verifies that excludes partial calories and displays only known chart nutrients.
     */
    @Test
    void includesKnownNutritionSubtotalsWhenNutrientsAreMissing() {
        NutritionTotals partial = NutritionTotals.fromKnown(null, 0.0, null, 10.0)
                .add(new NutritionTotals(50, 0, 2, 1));
        var meal = new PlannedMeal("partial", "breakfast",
                List.of(new FoodPortion("dish-partial", "Partial dish", 100, partial, true)));
        repository.plans.put(LAST_WEEK, new DailyMealPlan("partial-plan", LAST_WEEK, List.of(meal)));
        addLog(LAST_WEEK, 900);
        addPlan(LAST_WEEK.plusDays(1), 1000);
        addLog(LAST_WEEK.plusDays(1), 800);

        execute(LAST_WEEK);
        assertEquals(525.0, presenter.result.getAveragePlannedCalories(), DELTA);
        assertEquals(1700.0 / 1050.0 * 100, presenter.result.getCalorieIntakePercentage(), DELTA);

        var viewModel = new DietHistoryViewModel();
        new DietHistoryPresenter(viewModel).prepareSuccessView(presenter.result);
        var day = viewModel.getDailyChartData().get(0);
        assertFalse(day.hasPartialNutrition());
        assertEquals(50.0, day.getPlannedValue(Nutrient.CALORIES), DELTA);
        assertEquals(2.0, day.getPlannedValue(Nutrient.CARBS), DELTA);
        assertEquals(0.0, day.getPlannedValue(Nutrient.PROTEIN), DELTA);
        assertEquals(11.0, day.getPlannedValue(Nutrient.FAT), DELTA);
    }

    /**
     * Verifies current week excludes future dates.
     */
    @Test
    void testCurrentWeekExcludesFutureDates() {
        addPlan(TODAY, 2000);
        addLog(TODAY, 1800);

        addPlan(TODAY.plusDays(1), 3000);
        addLog(TODAY.plusDays(1), 2500);

        execute(TODAY);

        assertEquals(2000,
                presenter.result.getAveragePlannedCalories(), DELTA);
        assertEquals(1800,
                presenter.result.getAverageActualCalories(), DELTA);
        assertEquals(90,
                presenter.result.getCalorieIntakePercentage(), DELTA);

        for (int day = 1; day < 7; day++) {
            assertFalse(presenter.result.getDailyRecords()
                    .get(day).hasPlannedData());
            assertFalse(presenter.result.getDailyRecords()
                    .get(day).hasActualData());
        }

        assertEquals(1, repository.planReads);
        assertEquals(1, repository.logReads);
    }

    /**
     * Verifies weekly averages.
     */
    @Test
    void testWeeklyAverages() {
        addPlan(LAST_WEEK, 2000);
        addPlan(LAST_WEEK.plusDays(1), 2400);

        addLog(LAST_WEEK, 1800);
        addLog(LAST_WEEK.plusDays(1), 2200);

        execute(LAST_WEEK);

        assertEquals(2200,
                presenter.result.getAveragePlannedCalories(), DELTA);
        assertEquals(2000,
                presenter.result.getAverageActualCalories(), DELTA);
        assertEquals(4000.0 / 4400.0 * 100,
                presenter.result.getCalorieIntakePercentage(), DELTA);
    }

    /**
     * Verifies missing records excluded from averages.
     */
    @Test
    void testMissingRecordsExcludedFromAverages() {
        addPlan(LAST_WEEK, 2000);
        addPlan(LAST_WEEK.plusDays(1), 3000);

        addLog(LAST_WEEK, 1800);
        addLog(LAST_WEEK.plusDays(2), 2200);

        execute(LAST_WEEK);

        assertEquals(2500,
                presenter.result.getAveragePlannedCalories(), DELTA);
        assertEquals(2000,
                presenter.result.getAverageActualCalories(), DELTA);

        // Only Sunday contains both planned and actual data.
        assertEquals(90,
                presenter.result.getCalorieIntakePercentage(), DELTA);
    }

    /**
     * Verifies no comparable dates.
     */
    @Test
    void testNoComparableDates() {
        addPlan(LAST_WEEK, 2000);
        addLog(LAST_WEEK.plusDays(1), 1800);

        execute(LAST_WEEK);

        assertEquals(2000,
                presenter.result.getAveragePlannedCalories(), DELTA);
        assertEquals(1800,
                presenter.result.getAverageActualCalories(), DELTA);
        assertNull(presenter.result.getCalorieIntakePercentage());
    }

    /**
     * Verifies percentage can exceed one hundred.
     */
    @Test
    void testPercentageCanExceedOneHundred() {
        addPlan(LAST_WEEK, 2000);
        addLog(LAST_WEEK, 2500);

        execute(LAST_WEEK);

        assertEquals(125,
                presenter.result.getCalorieIntakePercentage(), DELTA);
    }

    /**
     * Verifies zero planned calories.
     */
    @Test
    void testZeroPlannedCalories() {
        addPlan(LAST_WEEK, 0);
        addLog(LAST_WEEK, 1000);

        execute(LAST_WEEK);

        assertEquals(0,
                presenter.result.getAveragePlannedCalories(), DELTA);
        assertTrue(presenter.result.getDailyRecords()
                .get(0).hasPlannedData());
        assertNull(presenter.result.getCalorieIntakePercentage());
    }

    /**
     * Verifies empty meals do not count as nutrition records.
     */
    @Test
    void testEmptyMealsDoNotCountAsNutritionRecords() {
        DailyMealPlan plan = new DailyMealPlan("plan", LAST_WEEK);
        plan.addMeal(new PlannedMeal("meal", "breakfast"));

        DailyFoodLog log = new DailyFoodLog("log", LAST_WEEK);
        log.addMeal(new RecordedMeal(
                "recorded", "breakfast", LAST_WEEK.atTime(8, 0)));

        repository.plans.put(LAST_WEEK, plan);
        repository.logs.put(LAST_WEEK, log);

        execute(LAST_WEEK);

        assertFalse(presenter.result.getDailyRecords()
                .get(0).hasPlannedData());
        assertFalse(presenter.result.getDailyRecords()
                .get(0).hasActualData());
        assertNull(presenter.result.getAveragePlannedCalories());
        assertNull(presenter.result.getAverageActualCalories());
    }

    /**
     * Verifies all four nutrients are preserved.
     */
    @Test
    void testAllFourNutrientsArePreserved() {
        addPlan(LAST_WEEK, 2000);
        addLog(LAST_WEEK, 1800);

        execute(LAST_WEEK);

        DailyNutritionHistoryData record =
                presenter.result.getDailyRecords().get(0);

        NutritionTotals planned = record.getPlannedNutrition();
        NutritionTotals actual = record.getActualNutrition();

        assertEquals(2000, planned.getCalories(), DELTA);
        assertEquals(100, planned.getProtein(), DELTA);
        assertEquals(200, planned.getCarbs(), DELTA);
        assertEquals(60, planned.getFat(), DELTA);

        assertEquals(1800, actual.getCalories(), DELTA);
        assertEquals(100, actual.getProtein(), DELTA);
        assertEquals(200, actual.getCarbs(), DELTA);
        assertEquals(60, actual.getFat(), DELTA);
    }

    /**
     * Verifies invalid week selection.
     */
    @Test
    void testInvalidWeekSelection() {
        interactor.execute(null);
        assertNotNull(presenter.error);
        assertNull(presenter.result);

        interactor.execute(new DietHistoryInputData(null));
        assertNotNull(presenter.error);

        execute(LAST_WEEK.plusDays(1));
        assertNotNull(presenter.error);
        assertNull(presenter.result);

        assertEquals(0, repository.planReads);
        assertEquals(0, repository.logReads);
    }

    /**
     * Verifies future week rejected.
     */
    @Test
    void testFutureWeekRejected() {
        execute(TODAY.plusWeeks(1));

        assertNotNull(presenter.error);
        assertNull(presenter.result);
        assertEquals(0, repository.planReads);
        assertEquals(0, repository.logReads);
    }

    /**
     * Verifies that execute.
     *
     * @param weekStart the Sunday of the selected week
     */
    private void execute(LocalDate weekStart) {
        presenter.result = null;
        presenter.error = null;

        interactor.execute(
                new DietHistoryInputData(weekStart));
    }

    /**
     * Verifies that add plan.
     *
     * @param date the selected calendar date
     * @param calories the calorie value in kilocalories
     */
    private void addPlan(LocalDate date, double calories) {
        PlannedMeal meal = new PlannedMeal(
                "planned-" + date,
                "breakfast",
                List.of(createPortion(calories)));

        DailyMealPlan plan = new DailyMealPlan(
                "plan-" + date,
                date,
                List.of(meal));

        repository.plans.put(date, plan);
    }

    /**
     * Verifies that add log.
     *
     * @param date the selected calendar date
     * @param calories the calorie value in kilocalories
     */
    private void addLog(LocalDate date, double calories) {
        RecordedMeal meal = new RecordedMeal(
                "recorded-" + date,
                "breakfast",
                date.atTime(8, 0),
                List.of(createPortion(calories)));

        DailyFoodLog log = new DailyFoodLog(
                "log-" + date,
                date,
                List.of(meal));

        repository.logs.put(date, log);
    }

    /**
     * Verifies that create portion.
     *
     * @param calories the calorie value in kilocalories
     * @return the resulting food portion
     */
    private FoodPortion createPortion(double calories) {
        return new FoodPortion(
                "food-id",
                "Test Food",
                100,
                new NutritionTotals(calories, 100, 200, 60));
    }

    private static class FakeRepository
            implements DietHistoryDataAccessInterface {

        private final Map<LocalDate, DailyMealPlan> plans =
                new HashMap<>();

        private final Map<LocalDate, DailyFoodLog> logs =
                new HashMap<>();

        private int planReads;
        private int logReads;

        /**
         * Retrieves the meal plan for the specified date.
         *
         * @param date the selected calendar date
         * @return the resulting daily meal plan
         */
        @Override
        public DailyMealPlan findPlanByDate(LocalDate date) {
            planReads++;
            return plans.get(date);
        }

        /**
         * Retrieves the actual food log for the specified date.
         *
         * @param date the selected calendar date
         * @return the resulting daily food log
         */
        @Override
        public DailyFoodLog findLogByDate(LocalDate date) {
            logReads++;
            return logs.get(date);
        }
    }

    private static class TestPresenter
            implements DietHistoryOutputBoundary {

        private DietHistoryOutputData result;
        private String error;

        /**
         * Publishes the successful use case result.
         *
         * @param outputData the use case result
         */
        @Override
        public void prepareSuccessView(
                DietHistoryOutputData outputData) {
            result = outputData;
        }

        /**
         * Publishes an error message for an unsuccessful request.
         *
         * @param errorMessage the error message to display
         */
        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
