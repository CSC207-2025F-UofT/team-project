package use_case.actual_meal.actual_meal_slot.add_actual_meal_slot;

import entity.DailyFoodLog;
import entity.MealSlot;
import entity.RecordedMeal;
import org.junit.jupiter.api.Test;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Tests creating an Actual slot without requiring a Planned meal plan. */
class AddActualMealSlotInteractorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 4);

    @Test
    void createsActualSlotWithoutAPlan() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        CapturingPresenter presenter = new CapturingPresenter();

        new AddActualMealSlotInteractor(dataAccess, presenter)
                .execute(new AddActualMealSlotInputData(DATE, "  Breakfast  "));

        assertNotNull(dataAccess.savedLog);
        assertEquals(DATE, dataAccess.savedLog.getDate());
        assertEquals(1, dataAccess.savedLog.getActualSlots().size());
        assertEquals("Breakfast",
                dataAccess.savedLog.getActualSlots().get(0).getName());
        assertTrue(dataAccess.savedLog.getRecordedMeals().isEmpty());
        assertNotNull(presenter.result);
        assertNull(presenter.error);
    }

    @Test
    void copiesExistingLogBeforeAddingSlot() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.storedLog = new DailyFoodLog("log-1", DATE);
        dataAccess.storedLog.addActualSlot(
                new MealSlot("breakfast", "Breakfast"));
        RecordedMeal originalMeal = new RecordedMeal(
                "meal-1", "breakfast", DATE.atTime(8, 0));
        dataAccess.storedLog.addMeal(originalMeal);
        CapturingPresenter presenter = new CapturingPresenter();

        new AddActualMealSlotInteractor(dataAccess, presenter)
                .execute(new AddActualMealSlotInputData(DATE, "Lunch"));

        assertEquals(1, dataAccess.storedLog.getActualSlots().size());
        assertEquals(2, dataAccess.savedLog.getActualSlots().size());
        assertEquals("Lunch",
                dataAccess.savedLog.getActualSlots().get(1).getName());
        assertNotSame(originalMeal,
                dataAccess.savedLog.getMealById("meal-1"));
        assertNotNull(presenter.result);
    }

    @Test
    void failedSaveLeavesStoredLogUnchanged() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.storedLog = new DailyFoodLog("log-1", DATE);
        dataAccess.failOnSave = true;
        CapturingPresenter presenter = new CapturingPresenter();

        new AddActualMealSlotInteractor(dataAccess, presenter)
                .execute(new AddActualMealSlotInputData(DATE, "Lunch"));

        assertTrue(dataAccess.storedLog.getActualSlots().isEmpty());
        assertNull(dataAccess.savedLog);
        assertNull(presenter.result);
        assertNotNull(presenter.error);
    }

    @Test
    void rejectsBlankSlotNameBeforeAccessingStorage() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        CapturingPresenter presenter = new CapturingPresenter();

        new AddActualMealSlotInteractor(dataAccess, presenter)
                .execute(new AddActualMealSlotInputData(DATE, "   "));

        assertEquals(0, dataAccess.readCount);
        assertNull(dataAccess.savedLog);
        assertNotNull(presenter.error);
    }

    private static final class FakeDataAccess
            implements ActualMealDataAccessInterface {
        private DailyFoodLog storedLog;
        private DailyFoodLog savedLog;
        private boolean failOnSave;
        private int readCount;

        @Override
        public DailyFoodLog findLogByDate(LocalDate date) {
            readCount++;
            return storedLog;
        }

        @Override
        public void saveLog(DailyFoodLog log)
                throws ActualMealDataAccessException {
            if (failOnSave) {
                throw new ActualMealDataAccessException("Save failed");
            }
            savedLog = log;
        }
    }

    private static final class CapturingPresenter
            implements AddActualMealSlotOutputBoundary {
        private AddActualMealSlotOutputData result;
        private String error;

        @Override
        public void prepareSuccessView(
                AddActualMealSlotOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
