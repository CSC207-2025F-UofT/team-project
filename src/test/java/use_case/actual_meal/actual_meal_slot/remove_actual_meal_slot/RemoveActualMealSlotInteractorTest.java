package use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import entity.DailyFoodLog;
import entity.MealSlot;
import entity.RecordedMeal;
import org.junit.jupiter.api.Test;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.ActualMealSlotOption;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class RemoveActualMealSlotInteractorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 4);

    @Test
    void removesOnlyTheSelectedSlotAndItsRecordedMeals() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.storedLog = logWithTwoSlots();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemoveActualMealSlotInteractor(dataAccess, presenter)
                .execute(new RemoveActualMealSlotInputData(DATE, "breakfast"));

        assertNotNull(dataAccess.savedLog);
        assertNull(dataAccess.savedLog.getActualSlotById("breakfast"));
        assertNull(dataAccess.savedLog.getMealById("breakfast-meal"));
        assertNotNull(dataAccess.savedLog.getActualSlotById("lunch"));
        assertNotNull(dataAccess.savedLog.getMealById("lunch-meal"));
        assertEquals("Breakfast", presenter.result.getSlotName());
        assertNull(presenter.error);
        // The DAO receives a replacement log, so a failed save cannot erase existing data.
        assertNotNull(dataAccess.storedLog.getActualSlotById("breakfast"));
        assertNotNull(dataAccess.storedLog.getMealById("breakfast-meal"));
    }

    @Test
    void rejectsAnUnknownSlotWithoutSaving() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.storedLog = logWithTwoSlots();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemoveActualMealSlotInteractor(dataAccess, presenter)
                .execute(new RemoveActualMealSlotInputData(DATE, "dinner"));

        assertNull(dataAccess.savedLog);
        assertNull(presenter.result);
        assertNotNull(presenter.error);
    }

    @Test
    void failedSaveLeavesTheStoredLogUnchanged() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.storedLog = logWithTwoSlots();
        dataAccess.failOnSave = true;
        CapturingPresenter presenter = new CapturingPresenter();

        new RemoveActualMealSlotInteractor(dataAccess, presenter)
                .execute(new RemoveActualMealSlotInputData(DATE, "breakfast"));

        assertNull(dataAccess.savedLog);
        assertNotNull(dataAccess.storedLog.getActualSlotById("breakfast"));
        assertNotNull(dataAccess.storedLog.getMealById("breakfast-meal"));
        assertNull(presenter.result);
        assertNotNull(presenter.error);
    }

    @Test
    void rejectsBlankSlotIdBeforeReadingStorage() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemoveActualMealSlotInteractor(dataAccess, presenter)
                .execute(new RemoveActualMealSlotInputData(DATE, "  "));

        assertEquals(0, dataAccess.readCount);
        assertNull(dataAccess.savedLog);
        assertNotNull(presenter.error);
    }

    @Test
    void listsOnlyActualSlotsIncludingEmptySlots() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.storedLog = logWithTwoSlots();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemoveActualMealSlotInteractor(dataAccess, presenter).loadOptions(DATE);

        assertEquals(2, presenter.options.size());
        assertEquals("breakfast", presenter.options.get(0).getId());
        assertEquals("Lunch", presenter.options.get(1).getName());
    }

    private static DailyFoodLog logWithTwoSlots() {
        DailyFoodLog log = new DailyFoodLog("log-1", DATE);
        log.addActualSlot(new MealSlot("breakfast", "Breakfast"));
        log.addActualSlot(new MealSlot("lunch", "Lunch"));
        log.addMeal(new RecordedMeal("breakfast-meal", "breakfast", DATE.atTime(8, 0)));
        log.addMeal(new RecordedMeal("lunch-meal", "lunch", DATE.atTime(12, 0)));
        return log;
    }

    private static final class FakeDataAccess implements ActualMealDataAccessInterface {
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
        public void saveLog(DailyFoodLog log) throws ActualMealDataAccessException {
            if (failOnSave) {
                throw new ActualMealDataAccessException("Save failed");
            }
            savedLog = log;
        }
    }

    private static final class CapturingPresenter implements RemoveActualMealSlotOutputBoundary {
        private RemoveActualMealSlotOutputData result;
        private String error;
        private java.util.List<ActualMealSlotOption> options;

        @Override
        public void prepareOptions(java.util.List<ActualMealSlotOption> options) {
            this.options = options;
        }

        @Override
        public void prepareSuccessView(RemoveActualMealSlotOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
