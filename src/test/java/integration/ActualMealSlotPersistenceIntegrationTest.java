package integration;

import data_access.JsonUserHistoryDataAccessObject;
import entity.DailyFoodLog;
import entity.FoodItem;
import entity.RecordedMeal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.actual_meal.slot.AddActualMealSlotInputData;
import use_case.actual_meal.slot.AddActualMealSlotInteractor;
import use_case.actual_meal.slot.AddActualMealSlotOutputBoundary;
import use_case.actual_meal.slot.AddActualMealSlotOutputData;
import use_case.actual_meal.slot.RemoveActualMealSlotInputData;
import use_case.actual_meal.slot.RemoveActualMealSlotInteractor;
import use_case.actual_meal.slot.RemoveActualMealSlotOutputBoundary;
import use_case.actual_meal.slot.RemoveActualMealSlotOutputData;
import use_case.food_bank.FoodBankLookup;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Verifies Actual slot use cases against the shared JSON history repository. */
class ActualMealSlotPersistenceIntegrationTest {
    @Test
    void addedSlotAndCascadingRemovalSurviveRepositoryRestart(@TempDir Path directory)
            throws Exception {
        Path file = directory.resolve("user_history.json");
        LocalDate date = LocalDate.of(2026, 12, 5);
        FoodBankLookup foodBank = new FoodBankLookup() {
            @Override
            public List<FoodItem> getAllFoods() {
                return List.of();
            }

            @Override
            public FoodItem getFoodById(String foodId) {
                return null;
            }
        };

        JsonUserHistoryDataAccessObject first =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        AddResult added = new AddResult();
        new AddActualMealSlotInteractor(first, added)
                .execute(new AddActualMealSlotInputData(date, "Breakfast"));
        assertNotNull(added.result);
        assertNull(added.error);
        String slotId = added.result.getSlotId();

        DailyFoodLog log = first.findLogByDate(date);
        log.addMeal(new RecordedMeal("recorded-1", slotId, date.atTime(8, 0)));
        first.saveLog(log);

        JsonUserHistoryDataAccessObject reopened =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog restored = reopened.findLogByDate(date);
        assertEquals("Breakfast", restored.getActualSlotById(slotId).getName());
        assertNotNull(restored.getMealById("recorded-1"));

        RemoveResult removed = new RemoveResult();
        new RemoveActualMealSlotInteractor(reopened, removed)
                .execute(new RemoveActualMealSlotInputData(date, slotId));
        assertNotNull(removed.result);
        assertNull(removed.error);

        JsonUserHistoryDataAccessObject reopenedAgain =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog finalLog = reopenedAgain.findLogByDate(date);
        assertNull(finalLog.getActualSlotById(slotId));
        assertNull(finalLog.getMealById("recorded-1"));
    }

    private static final class AddResult implements AddActualMealSlotOutputBoundary {
        private AddActualMealSlotOutputData result;
        private String error;

        @Override
        public void prepareSuccessView(AddActualMealSlotOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static final class RemoveResult implements RemoveActualMealSlotOutputBoundary {
        private RemoveActualMealSlotOutputData result;
        private String error;

        @Override
        public void prepareOptions(List<use_case.actual_meal.slot.ActualMealSlotOption> options) {
            // This test exercises the mutation path only.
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
