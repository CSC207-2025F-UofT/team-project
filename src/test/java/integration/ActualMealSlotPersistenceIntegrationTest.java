package integration;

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
import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.*;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotInputData;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotInteractor;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotOutputBoundary;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotOutputData;
import use_case.food_bank.FoodBankLookupDataAccessInterface;
import use_case.daily_summary.DailySummaryInputData;
import use_case.daily_summary.DailySummaryInteractor;
import use_case.daily_summary.DailySummaryOutputBoundary;
import use_case.daily_summary.DailySummaryOutputData;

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
        FoodBankLookupDataAccessInterface foodBank = new FoodBankLookupDataAccessInterface() {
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
        FoodPortion plannedPortion = new FoodPortion("planned-food", "Rice", 100,
                new NutritionTotals(130, 3, 28, 0));
        first.save(new DailyMealPlan("plan-1", date,
                        List.of(new PlannedMeal("planned-meal", "planned-slot",
                                List.of(plannedPortion)))),
                new MealSchedule(List.of(new MealSlot("planned-slot", "Planned Breakfast"))));

        AddResult added = new AddResult();
        new AddActualMealSlotInteractor(first, added)
                .execute(new AddActualMealSlotInputData(date, "Breakfast"));
        assertNotNull(added.result);
        assertNull(added.error);
        String slotId = added.result.getSlotId();

        AddResult unrelated = new AddResult();
        new AddActualMealSlotInteractor(first, unrelated)
                .execute(new AddActualMealSlotInputData(date, "Snack"));
        assertNotNull(unrelated.result);
        String unrelatedSlotId = unrelated.result.getSlotId();

        DailyFoodLog log = first.findLogByDate(date);
        FoodPortion actualPortion = new FoodPortion("actual-food", "Egg", 100,
                new NutritionTotals(150, 12, 1, 10));
        log.addMeal(new RecordedMeal("recorded-1", slotId, date.atTime(8, 0),
                List.of(actualPortion)));
        log.addMeal(new RecordedMeal("recorded-2", unrelatedSlotId, date.atTime(10, 0)));
        first.saveLog(log);

        JsonUserHistoryDataAccessObject reopened =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog restored = reopened.findLogByDate(date);
        assertEquals("Breakfast", restored.getActualSlotById(slotId).getName());
        assertNotNull(restored.getMealById("recorded-1"));
        assertEquals("Snack", restored.getActualSlotById(unrelatedSlotId).getName());
        assertNotNull(restored.getMealById("recorded-2"));
        assertEquals("Planned Breakfast", reopened.findScheduleByPlanId("plan-1")
                .getSlotById("planned-slot").getName());

        SummaryResult summary = new SummaryResult();
        new DailySummaryInteractor(reopened, summary)
                .execute(new DailySummaryInputData(date));
        assertNull(summary.error);
        assertEquals(1, summary.result.getPlannedMeals().size());
        assertEquals(2, summary.result.getActualMeals().size());
        assertEquals(130, summary.result.getPlannedTotal().getCalories(), 0.001);
        assertEquals(150, summary.result.getActualTotal().getCalories(), 0.001);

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
        assertNotNull(finalLog.getActualSlotById(unrelatedSlotId));
        assertNotNull(finalLog.getMealById("recorded-2"));
        assertEquals("Planned Breakfast", reopenedAgain.findScheduleByPlanId("plan-1")
                .getSlotById("planned-slot").getName());
        assertEquals("planned-food", reopenedAgain.findPlanByDate(date)
                .getMealBySlotId("planned-slot").getPortions().get(0).getFoodId());
        assertEquals(130, reopenedAgain.findPlanByDate(date)
                .getTotalNutrition().getCalories(), 0.001);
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
        public void prepareOptions(List<ActualMealSlotOption> options) {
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

    private static final class SummaryResult implements DailySummaryOutputBoundary {
        private DailySummaryOutputData result;
        private String error;

        @Override
        public void prepareSuccessView(DailySummaryOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
