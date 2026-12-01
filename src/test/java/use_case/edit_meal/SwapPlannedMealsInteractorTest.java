package use_case.edit_meal;

import entity.DailyMealPlan;
import entity.FoodItem;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.PlannedMeal;
import org.junit.jupiter.api.Test;
import use_case.edit_meal.swap.SwapPlannedMealsInputData;
import use_case.edit_meal.swap.SwapPlannedMealsInteractor;
import use_case.edit_meal.swap.SwapPlannedMealsOutputBoundary;
import use_case.edit_meal.swap.SwapPlannedMealsOutputData;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SwapPlannedMealsInteractorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 30);

    @Test
    void swapsContentsWhileKeepingMealAndSlotIds() {
        FakeDataAccess dao = new FakeDataAccess();
        DailyMealPlan original = dao.savedPlan;
        Presenter presenter = new Presenter();

        new SwapPlannedMealsInteractor(dao, presenter).execute(
                new SwapPlannedMealsInputData(DATE, "breakfast", "lunch"));

        assertNull(presenter.error);
        assertNotSame(original, dao.savedPlan);
        assertEquals("meal-breakfast", dao.savedPlan.getMealBySlotId("breakfast").getId());
        assertEquals("meal-lunch", dao.savedPlan.getMealBySlotId("lunch").getId());
        assertEquals("chicken", dao.savedPlan.getMealBySlotId("breakfast")
                .getPortions().get(0).getFoodId());
        assertEquals("oats", dao.savedPlan.getMealBySlotId("lunch")
                .getPortions().get(0).getFoodId());
        assertEquals("rice", dao.savedPlan.getMealBySlotId("dinner")
                .getPortions().get(0).getFoodId());
        assertEquals(75, presenter.swapOutput.getFirstMealCalories());
        assertEquals(200, presenter.swapOutput.getSecondMealCalories());
        assertEquals(379, presenter.swapOutput.getDailyCalories());
        assertEquals("oats", original.getMealBySlotId("breakfast")
                .getPortions().get(0).getFoodId());
        assertEquals(1, dao.saveCount);
    }

    @Test
    void rejectsSameMealSlotWithoutSaving() {
        FakeDataAccess dao = new FakeDataAccess();
        Presenter presenter = new Presenter();

        new SwapPlannedMealsInteractor(dao, presenter).execute(
                new SwapPlannedMealsInputData(DATE, "breakfast", "breakfast"));
        assertEquals("Select two different meal slots.", presenter.error);

        assertEquals(0, dao.saveCount);
    }

    @Test
    void failedSaveDoesNotMutateTheStoredPlan() {
        FakeDataAccess dao = new FakeDataAccess();
        DailyMealPlan original = dao.savedPlan;
        dao.failSave = true;
        Presenter presenter = new Presenter();

        new SwapPlannedMealsInteractor(dao, presenter).execute(
                new SwapPlannedMealsInputData(DATE, "breakfast", "lunch"));
        assertEquals("Unable to save the meal plan. Please try again.", presenter.error);
        assertSame(original, dao.savedPlan);

        assertEquals("chicken", original.getMealBySlotId("lunch")
                .getPortions().get(0).getFoodId());
    }

    private static final class FakeDataAccess implements PlannedMealDataAccessInterface {
        private final MealSchedule schedule = new MealSchedule(List.of(
                new MealSlot("breakfast", "Breakfast"),
                new MealSlot("lunch", "Lunch"),
                new MealSlot("dinner", "Dinner")));
        private DailyMealPlan savedPlan = new DailyMealPlan("plan-1", DATE);
        private int saveCount;
        private boolean failSave;

        FakeDataAccess() {
            add("meal-breakfast", "breakfast", "oats", 200, 100);
            add("meal-lunch", "lunch", "chicken", 150, 50);
            add("meal-dinner", "dinner", "rice", 130, 80);
        }

        private void add(String mealId, String slotId, String foodId,
                         double caloriesPer100g, double grams) {
            FoodItem food = new FoodItem(foodId, foodId,
                    new NutritionTotals(caloriesPer100g, 0, 0, 0));
            PlannedMeal meal = new PlannedMeal(mealId, slotId);
            meal.addPortion(FoodPortion.from(food, grams));
            savedPlan.addMeal(meal);
        }

        @Override
        public DailyMealPlan findPlanByDate(LocalDate date) {
            return DATE.equals(date) ? savedPlan : null;
        }

        @Override
        public MealSchedule findScheduleByPlanId(String planId) {
            return savedPlan.getId().equals(planId) ? schedule : null;
        }

        @Override
        public List<FoodItem> findAllFoods() {
            return List.of();
        }

        @Override
        public FoodItem findFoodById(String foodId) {
            return null;
        }

        @Override
        public void saveUpdatedPlan(DailyMealPlan plan)
                throws PlannedMealDataAccessException {
            if (failSave) {
                throw new PlannedMealDataAccessException("Simulated failure");
            }
            savedPlan = plan;
            saveCount++;
        }
    }

    private static final class Presenter implements SwapPlannedMealsOutputBoundary {
        private SwapPlannedMealsOutputData swapOutput;
        private String error;

        @Override
        public void prepareSuccessView(SwapPlannedMealsOutputData outputData) {
            swapOutput = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
