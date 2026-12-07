package integration;

import data_access.food_bank.InMemoryFoodBankDataAccessObject;
import data_access.user_history.JsonUserHistoryDataAccessObject;
import entity.DailyFoodLog;
import entity.FoodItem;
import entity.MealSlot;
import entity.NutritionTotals;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionPresenter;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionViewModel;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionPresenter;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionViewModel;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionPresenter;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInputData;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInteractor;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionInputData;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionInteractor;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionInputData;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionInteractor;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Confirms an added Actual food portion survives a repository reopen. */
class AddActualPortionPersistenceIntegrationTest {
    @Test
    void savesFoodInActualSlotWithoutAPlannedMeal(@TempDir Path directory)
            throws Exception {
        LocalDate date = LocalDate.of(2026, 12, 5);
        Path file = directory.resolve("user-history.json");
        InMemoryFoodBankDataAccessObject foodBank = new InMemoryFoodBankDataAccessObject();
        foodBank.addFood(new FoodItem("rice", "Rice",
                new NutritionTotals(100, 2, 20, 0)));
        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog log = new DailyFoodLog("log-1", date);
        log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        history.saveLog(log);

        AddActualPortionViewModel viewModel = new AddActualPortionViewModel();
        new AddActualPortionInteractor(history, foodBank,
                new AddActualPortionPresenter(viewModel))
                .execute(new AddActualPortionInputData(
                        date, "actual-lunch", "rice", 75));

        assertTrue(viewModel.isSuccess());
        JsonUserHistoryDataAccessObject reopened =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog restored = reopened.findLogByDate(date);
        assertEquals(1, restored.getActualSlots().size());
        assertEquals(1, restored.getRecordedMeals().size());
        assertEquals("actual-lunch",
                restored.getRecordedMeals().get(0).getMealSlotId());
        assertEquals(75, restored.getTotalNutrition().getCalories(), 0.0001);
        assertNull(reopened.findPlanByDate(date));
    }

    @Test
    void removingOnePortionPersistsWithoutRemovingItsSlot(@TempDir Path directory)
            throws Exception {
        LocalDate date = LocalDate.of(2026, 12, 5);
        Path file = directory.resolve("user-history.json");
        InMemoryFoodBankDataAccessObject foodBank = new InMemoryFoodBankDataAccessObject();
        foodBank.addFood(new FoodItem("rice", "Rice",
                new NutritionTotals(100, 2, 20, 0)));
        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog log = new DailyFoodLog("log-1", date);
        log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        history.saveLog(log);

        AddActualPortionViewModel addModel = new AddActualPortionViewModel();
        AddActualPortionInteractor add = new AddActualPortionInteractor(history,
                foodBank, new AddActualPortionPresenter(addModel));
        add.execute(new AddActualPortionInputData(date, "actual-lunch", "rice", 50));
        add.execute(new AddActualPortionInputData(date, "actual-lunch", "rice", 100));
        String firstMealId = history.findLogByDate(date).getRecordedMeals().get(0).getId();

        RemoveActualPortionViewModel removeModel = new RemoveActualPortionViewModel();
        new RemoveActualPortionInteractor(history,
                new RemoveActualPortionPresenter(removeModel))
                .execute(new RemoveActualPortionInputData(
                        date, "actual-lunch", firstMealId, 0));

        assertTrue(removeModel.isSuccess());
        DailyFoodLog restored = new JsonUserHistoryDataAccessObject(file, foodBank)
                .findLogByDate(date);
        assertEquals(1, restored.getActualSlots().size());
        assertEquals(1, restored.getRecordedMeals().size());
        assertEquals(100, restored.getTotalNutrition().getCalories(), 0.0001);
    }

    @Test
    void changingGramsUsesSavedNutritionAfterFoodBankEdit(@TempDir Path directory)
            throws Exception {
        LocalDate date = LocalDate.of(2026, 12, 5);
        Path file = directory.resolve("user-history.json");
        InMemoryFoodBankDataAccessObject foodBank = new InMemoryFoodBankDataAccessObject();
        foodBank.addFood(new FoodItem("rice", "Rice",
                new NutritionTotals(100, 2, 20, 0)));
        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog log = new DailyFoodLog("log-1", date);
        log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        history.saveLog(log);

        AddActualPortionViewModel addModel = new AddActualPortionViewModel();
        new AddActualPortionInteractor(history, foodBank,
                new AddActualPortionPresenter(addModel))
                .execute(new AddActualPortionInputData(
                        date, "actual-lunch", "rice", 50));
        String mealId = history.findLogByDate(date).getRecordedMeals().get(0).getId();
        foodBank.updateFood(new FoodItem("rice", "Rice",
                new NutritionTotals(300, 6, 60, 0)));

        ChangeActualPortionViewModel changeModel = new ChangeActualPortionViewModel();
        new ChangeActualPortionInteractor(history,
                new ChangeActualPortionPresenter(changeModel))
                .execute(new ChangeActualPortionInputData(
                        date, "actual-lunch", mealId, 0, 100));

        assertTrue(changeModel.isSuccess());
        DailyFoodLog restored = new JsonUserHistoryDataAccessObject(file, foodBank)
                .findLogByDate(date);
        assertEquals(100, restored.getTotalNutrition().getCalories(), 0.0001);
        assertEquals(100, restored.getRecordedMeals().get(0).getPortions()
                .get(0).getQuantityGrams(), 0.0001);
    }
}
