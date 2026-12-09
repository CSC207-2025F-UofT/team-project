package use_case.actual_meal.actual_portion.remove_actual_portion;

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

/** Tests removing one recorded portion without changing other meals. */
class RemoveActualPortionInteractorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);
    private FakeHistory history;
    private TestPresenter presenter;
    private RemoveActualPortionInteractor interactor;

    @BeforeEach
    void setUp() {
        history = new FakeHistory();
        history.log = new DailyFoodLog("log-1", DATE);
        history.log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        history.log.addActualSlot(new MealSlot("actual-dinner", "Dinner"));

        RecordedMeal lunch = new RecordedMeal("meal-1", "actual-lunch",
                DATE.atTime(12, 0));
        lunch.addPortion(portion("Rice", 50));
        lunch.addPortion(portion("Rice", 100));
        history.log.addMeal(lunch);
        RecordedMeal laterLunch = new RecordedMeal("meal-2", "actual-lunch",
                DATE.atTime(13, 0));
        laterLunch.addPortion(portion("Chicken", 75));
        history.log.addMeal(laterLunch);
        RecordedMeal dinner = new RecordedMeal("meal-3", "actual-dinner",
                DATE.atTime(18, 0));
        dinner.addPortion(portion("Rice", 80));
        history.log.addMeal(dinner);

        presenter = new TestPresenter();
        interactor = new RemoveActualPortionInteractor(history, presenter);
    }

    @Test
    void loadsOnlyTheSelectedSlotsPortionsWithStableIdentifiers() {
        interactor.loadOptions(DATE, "actual-lunch");

        assertEquals(3, presenter.options.getPortions().size());
        assertEquals("meal-1", presenter.options.getPortions().get(1).getRecordedMealId());
        assertEquals(1, presenter.options.getPortions().get(1).getPortionIndex());
        assertEquals("meal-2", presenter.options.getPortions().get(2).getRecordedMealId());
    }

    @Test
    void removesOnlyTheChosenDuplicatePortion() {
        interactor.execute(new RemoveActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 1));

        assertNotNull(presenter.success);
        assertEquals(1, history.saveCount);
        assertEquals(1, history.log.getMealById("meal-1").getPortions().size());
        assertEquals(50, history.log.getMealById("meal-1")
                .getPortions().get(0).getQuantityGrams(), 0.0001);
        assertEquals(1, history.log.getMealById("meal-2").getPortions().size());
        assertEquals(1, history.log.getMealById("meal-3").getPortions().size());
        assertEquals(2, history.log.getActualSlots().size());
    }

    @Test
    void removesEmptyRecordedMealButKeepsItsActualSlot() {
        interactor.execute(new RemoveActualPortionInputData(
                DATE, "actual-lunch", "meal-2", 0));

        assertNull(history.log.getMealById("meal-2"));
        assertNotNull(history.log.getActualSlotById("actual-lunch"));
        assertEquals(2, history.log.getRecordedMeals().size());
    }

    @Test
    void rejectsWrongSlotAndStalePortionWithoutSaving() {
        interactor.execute(new RemoveActualPortionInputData(
                DATE, "actual-dinner", "meal-1", 0));
        assertTrue(presenter.failure.contains("no longer exists"));
        interactor.execute(new RemoveActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 5));
        assertEquals(0, history.saveCount);
        assertEquals(2, history.log.getMealById("meal-1").getPortions().size());
    }

    @Test
    void failedSaveDoesNotChangeStoredMeals() {
        DailyFoodLog original = history.log;
        history.failSave = true;

        interactor.execute(new RemoveActualPortionInputData(
                DATE, "actual-lunch", "meal-1", 0));

        assertNull(presenter.success);
        assertNotNull(presenter.failure);
        assertEquals(2, original.getMealById("meal-1").getPortions().size());
    }

    private static FoodPortion portion(String foodName, double grams) {
        return new FoodPortion(foodName.toLowerCase(), foodName, grams,
                new NutritionTotals(grams, 0, 0, 0));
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

    private static final class TestPresenter implements RemoveActualPortionOutputBoundary {
        private RemoveActualPortionOptionsOutputData options;
        private RemoveActualPortionOutputData success;
        private String failure;

        @Override
        public void prepareOptionsView(RemoveActualPortionOptionsOutputData outputData) {
            options = outputData;
        }

        @Override
        public void prepareSuccessView(RemoveActualPortionOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }
}
