package use_case.actual_meal.actual_portion.change_actual_portion;

import entity.DailyFoodLog;
import entity.FoodPortion;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.RecordedMeal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests resizing recorded portions from their saved nutrition snapshots. */
class ChangeActualPortionInteractorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);
    private FakeHistory history;
    private TestPresenter presenter;
    private ChangeActualPortionInteractor interactor;

    @BeforeEach
    void setUp() {
        history = new FakeHistory();
        history.log = new DailyFoodLog("log-1", DATE);
        history.log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        history.log.addActualSlot(new MealSlot("actual-dinner", "Dinner"));
        RecordedMeal lunch = new RecordedMeal("meal-1", "actual-lunch",
                DATE.atTime(12, 30));
        lunch.addPortion(new FoodPortion("rice", "Rice", 50,
                new NutritionTotals(60, 2, 10, 1)));
        lunch.addPortion(new FoodPortion("chicken", "Chicken", 80,
                new NutritionTotals(120, 20, 0, 4)));
        history.log.addMeal(lunch);
        RecordedMeal dinner = new RecordedMeal("meal-2", "actual-dinner",
                DATE.atTime(18, 0));
        dinner.addPortion(new FoodPortion("rice", "Rice", 100,
                new NutritionTotals(120, 4, 20, 2)));
        history.log.addMeal(dinner);
        presenter = new TestPresenter();
        interactor = new ChangeActualPortionInteractor(history, presenter);
    }

    @Test
    void listsOnlyPortionsInTheSelectedActualSlot() {
        interactor.loadOptions(DATE, "actual-lunch");

        assertEquals(2, presenter.options.getPortions().size());
        assertEquals("meal-1", presenter.options.getPortions().get(0).getRecordedMealId());
        assertEquals(0, presenter.options.getPortions().get(0).getPortionIndex());
        assertEquals(50, presenter.options.getPortions().get(0).getGrams(), 0.0001);
    }

    @Test
    void consecutiveEditsRescaleOriginalSnapshotAndLeaveOtherFoodUntouched() {
        interactor.execute(new ChangeActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 0, 100));
        interactor.execute(new ChangeActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 0, 150));

        assertEquals(2, history.saveCount);
        FoodPortion rice = history.log.getMealById("meal-1").getPortions().get(0);
        assertEquals(150, rice.getQuantityGrams(), 0.0001);
        assertEquals(180, rice.getNutrition().getCalories(), 0.0001);
        assertEquals(6, rice.getNutrition().getProtein(), 0.0001);
        assertEquals(30, rice.getNutrition().getCarbs(), 0.0001);
        assertEquals(3, rice.getNutrition().getFat(), 0.0001);
        assertEquals(80, history.log.getMealById("meal-1").getPortions()
                .get(1).getQuantityGrams(), 0.0001);
        assertEquals(100, history.log.getMealById("meal-2").getPortions()
                .get(0).getQuantityGrams(), 0.0001);
        assertEquals(DATE.atTime(12, 30),
                history.log.getMealById("meal-1").getConsumedAt());
        assertEquals(2, history.log.getActualSlots().size());
        assertNotNull(presenter.success);
    }

    @Test
    void rejectsInvalidQuantityAndWrongSlotWithoutSaving() {
        interactor.execute(new ChangeActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 0, 0));
        assertTrue(presenter.failure.contains("positive"));
        interactor.execute(new ChangeActualPortionInputData(
                DATE, "actual-dinner", "meal-1", 0, 100));
        assertTrue(presenter.failure.contains("no longer exists"));
        interactor.execute(new ChangeActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 5, 100));
        assertEquals(0, history.saveCount);
    }

    @Test
    void rejectsOverflowWithoutChangingTheStoredPortion() {
        interactor.execute(new ChangeActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 0, Double.MAX_VALUE));

        assertTrue(presenter.failure.contains("out of range"));
        assertEquals(0, history.saveCount);
        assertEquals(50, history.log.getMealById("meal-1")
                .getPortions().get(0).getQuantityGrams(), 0.0001);
    }

    @Test
    void failedSaveLeavesThePreviousRecordUntouched() {
        DailyFoodLog original = history.log;
        history.failSave = true;

        interactor.execute(new ChangeActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 0, 100));

        assertNull(presenter.success);
        assertNotNull(presenter.failure);
        assertEquals(50, original.getMealById("meal-1")
                .getPortions().get(0).getQuantityGrams(), 0.0001);
    }

    private static final class FakeHistory implements ActualMealDataAccessInterface {
        private DailyFoodLog log;
        private boolean failSave;
        private int saveCount;

        @Override
        public DailyFoodLog findLogByDate(LocalDate date) {
            return log;
        }

        @Override
        public void saveLog(DailyFoodLog updated) throws ActualMealDataAccessException {
            if (failSave) {
                throw new ActualMealDataAccessException("write failed");
            }
            log = updated;
            saveCount++;
        }
    }

    private static final class TestPresenter implements ChangeActualPortionOutputBoundary {
        private ChangeActualPortionOptionsOutputData options;
        private ChangeActualPortionOutputData success;
        private String failure;

        @Override
        public void prepareOptionsView(ChangeActualPortionOptionsOutputData outputData) {
            options = outputData;
        }

        @Override
        public void prepareSuccessView(ChangeActualPortionOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }
}
