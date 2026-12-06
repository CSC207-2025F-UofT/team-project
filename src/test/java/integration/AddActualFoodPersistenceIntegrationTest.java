package integration;

import data_access.InMemoryFoodDataAccessObject;
import data_access.JsonUserHistoryDataAccessObject;
import entity.DailyFoodLog;
import entity.FoodItem;
import entity.MealSlot;
import entity.NutritionTotals;
import interface_adapter.actual_meal.AddActualFoodPresenter;
import interface_adapter.actual_meal.AddActualFoodViewModel;
import interface_adapter.actual_meal.RemoveActualFoodPresenter;
import interface_adapter.actual_meal.RemoveActualFoodViewModel;
import interface_adapter.actual_meal.ChangeActualFoodPresenter;
import interface_adapter.actual_meal.ChangeActualFoodViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.actual_meal.food.AddActualFoodInputData;
import use_case.actual_meal.food.AddActualFoodInteractor;
import use_case.actual_meal.food.RemoveActualFoodInputData;
import use_case.actual_meal.food.RemoveActualFoodInteractor;
import use_case.actual_meal.food.ChangeActualFoodInputData;
import use_case.actual_meal.food.ChangeActualFoodInteractor;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Confirms an added Actual food portion survives a repository reopen. */
class AddActualFoodPersistenceIntegrationTest {
    @Test
    void savesFoodInActualSlotWithoutAPlannedMeal(@TempDir Path directory)
            throws Exception {
        LocalDate date = LocalDate.of(2026, 12, 5);
        Path file = directory.resolve("user-history.json");
        InMemoryFoodDataAccessObject foodBank = new InMemoryFoodDataAccessObject();
        foodBank.addFood(new FoodItem("rice", "Rice",
                new NutritionTotals(100, 2, 20, 0)));
        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog log = new DailyFoodLog("log-1", date);
        log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        history.saveLog(log);

        AddActualFoodViewModel viewModel = new AddActualFoodViewModel();
        new AddActualFoodInteractor(history, foodBank,
                new AddActualFoodPresenter(viewModel))
                .execute(new AddActualFoodInputData(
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
        InMemoryFoodDataAccessObject foodBank = new InMemoryFoodDataAccessObject();
        foodBank.addFood(new FoodItem("rice", "Rice",
                new NutritionTotals(100, 2, 20, 0)));
        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog log = new DailyFoodLog("log-1", date);
        log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        history.saveLog(log);

        AddActualFoodViewModel addModel = new AddActualFoodViewModel();
        AddActualFoodInteractor add = new AddActualFoodInteractor(history,
                foodBank, new AddActualFoodPresenter(addModel));
        add.execute(new AddActualFoodInputData(date, "actual-lunch", "rice", 50));
        add.execute(new AddActualFoodInputData(date, "actual-lunch", "rice", 100));
        String firstMealId = history.findLogByDate(date).getRecordedMeals().get(0).getId();

        RemoveActualFoodViewModel removeModel = new RemoveActualFoodViewModel();
        new RemoveActualFoodInteractor(history,
                new RemoveActualFoodPresenter(removeModel))
                .execute(new RemoveActualFoodInputData(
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
        InMemoryFoodDataAccessObject foodBank = new InMemoryFoodDataAccessObject();
        foodBank.addFood(new FoodItem("rice", "Rice",
                new NutritionTotals(100, 2, 20, 0)));
        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyFoodLog log = new DailyFoodLog("log-1", date);
        log.addActualSlot(new MealSlot("actual-lunch", "Lunch"));
        history.saveLog(log);

        AddActualFoodViewModel addModel = new AddActualFoodViewModel();
        new AddActualFoodInteractor(history, foodBank,
                new AddActualFoodPresenter(addModel))
                .execute(new AddActualFoodInputData(
                        date, "actual-lunch", "rice", 50));
        String mealId = history.findLogByDate(date).getRecordedMeals().get(0).getId();
        foodBank.updateFood(new FoodItem("rice", "Rice",
                new NutritionTotals(300, 6, 60, 0)));

        ChangeActualFoodViewModel changeModel = new ChangeActualFoodViewModel();
        new ChangeActualFoodInteractor(history,
                new ChangeActualFoodPresenter(changeModel))
                .execute(new ChangeActualFoodInputData(
                        date, "actual-lunch", mealId, 0, 100));

        assertTrue(changeModel.isSuccess());
        DailyFoodLog restored = new JsonUserHistoryDataAccessObject(file, foodBank)
                .findLogByDate(date);
        assertEquals(100, restored.getTotalNutrition().getCalories(), 0.0001);
        assertEquals(100, restored.getRecordedMeals().get(0).getPortions()
                .get(0).getQuantityGrams(), 0.0001);
    }
}
