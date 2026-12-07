package integration;

import data_access.food_bank.InMemoryFoodBankDataAccessObject;
import data_access.user_history.JsonUserHistoryDataAccessObject;
import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.PlannedMeal;
import entity.RecordedMeal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsInputData;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsInteractor;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsOutputBoundary;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsOutputData;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Verifies an empty-slot swap through the shared JSON history repository. */
class SwapPlannedMealsPersistenceIntegrationTest {
    @Test
    void movedPortionsSurviveReloadWithoutChangingScheduleOrActualMeals(
            @TempDir Path directory) throws Exception {
        Path file = directory.resolve("user_history.json");
        LocalDate date = LocalDate.of(2026, 12, 6);
        InMemoryFoodBankDataAccessObject foodBank = new InMemoryFoodBankDataAccessObject();
        JsonUserHistoryDataAccessObject repository =
                new JsonUserHistoryDataAccessObject(file, foodBank);

        FoodPortion oats = new FoodPortion("oats", "Oats", 100,
                new NutritionTotals(100, 4, 18, 2));
        FoodPortion rice = new FoodPortion("rice", "Rice", 150,
                new NutritionTotals(195, 4, 42, 1));
        repository.save(new DailyMealPlan("plan", date, List.of(
                        new PlannedMeal("planned-breakfast", "breakfast", List.of(oats)),
                        new PlannedMeal("planned-dinner", "dinner", List.of(rice)))),
                new MealSchedule(List.of(
                        new MealSlot("breakfast", "Breakfast"),
                        new MealSlot("lunch", "Lunch"),
                        new MealSlot("dinner", "Dinner"))));

        FoodPortion egg = new FoodPortion("egg", "Egg", 50,
                new NutritionTotals(75, 6, 1, 5));
        repository.saveLog(new DailyFoodLog("log", date,
                List.of(new MealSlot("actual-breakfast", "Breakfast eaten")),
                List.of(new RecordedMeal("recorded-breakfast", "actual-breakfast",
                        date.atTime(8, 0), List.of(egg)))));

        Presenter presenter = new Presenter();
        new SwapPlannedMealsInteractor(repository, presenter).execute(
                new SwapPlannedMealsInputData(date, "breakfast", "lunch"));
        assertNull(presenter.error);
        assertNotNull(presenter.result);
        assertEquals(295, presenter.result.getDailyCalories());

        JsonUserHistoryDataAccessObject reopened =
                new JsonUserHistoryDataAccessObject(file, foodBank);
        DailyMealPlan plan = reopened.findPlanByDate(date);
        assertNull(plan.getMealBySlotId("breakfast"));
        PlannedMeal lunch = plan.getMealBySlotId("lunch");
        assertNotNull(lunch);
        assertNotEquals("planned-breakfast", lunch.getId());
        assertNotEquals("planned-dinner", lunch.getId());
        assertEquals(1, lunch.getPortions().size());
        assertEquals("oats", lunch.getPortions().get(0).getFoodId());
        assertEquals("planned-dinner", plan.getMealBySlotId("dinner").getId());
        assertEquals("rice", plan.getMealBySlotId("dinner")
                .getPortions().get(0).getFoodId());
        assertEquals(2, plan.getPlannedMeals().size());

        NutritionTotals total = plan.getTotalNutrition();
        assertEquals(295, total.getCalories());
        assertEquals(8, total.getProtein());
        assertEquals(60, total.getCarbs());
        assertEquals(3, total.getFat());

        MealSchedule schedule = reopened.findScheduleByPlanId("plan");
        assertEquals(List.of("breakfast", "lunch", "dinner"), schedule.getSlots()
                .stream().map(MealSlot::getId).collect(Collectors.toList()));
        assertEquals(List.of("Breakfast", "Lunch", "Dinner"), schedule.getSlots()
                .stream().map(MealSlot::getName).collect(Collectors.toList()));

        DailyFoodLog log = reopened.findLogByDate(date);
        assertEquals("Breakfast eaten", log.getActualSlotById("actual-breakfast").getName());
        assertEquals(1, log.getRecordedMeals().size());
        assertEquals("recorded-breakfast", log.getRecordedMeals().get(0).getId());
        assertEquals("egg", log.getRecordedMeals().get(0)
                .getPortions().get(0).getFoodId());
    }

    private static final class Presenter implements SwapPlannedMealsOutputBoundary {
        private SwapPlannedMealsOutputData result;
        private String error;

        @Override
        public void prepareSuccessView(SwapPlannedMealsOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
