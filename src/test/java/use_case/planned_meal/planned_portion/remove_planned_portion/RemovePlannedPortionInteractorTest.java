package use_case.planned_meal.planned_portion.remove_planned_portion;

import entity.DailyMealPlan;
import entity.FoodItem;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.PlannedMeal;
import org.junit.jupiter.api.Test;

import use_case.planned_meal.PlannedMealDataAccessException;
import use_case.planned_meal.PlannedMealDataAccessInterface;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests removal of one Planned portion and preservation of other plan data. */
class RemovePlannedPortionInteractorTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 27);
    private static final String SLOT_ID = "breakfast-slot";

    @Test
    void removesSelectedPortionAndUpdatesNutrition() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.savedPlan.getMealBySlotId(SLOT_ID)
                .addPortion(FoodPortion.from(dataAccess.food, 50));
        DailyMealPlan originalPlan = dataAccess.savedPlan;
        FakePresenter presenter = new FakePresenter();

        new RemovePlannedPortionInteractor(dataAccess, presenter)
                .execute(new RemovePlannedPortionInputData(
                        DATE, SLOT_ID, 0));

        PlannedMeal updatedMeal =
                dataAccess.savedPlan.getMealBySlotId(SLOT_ID);
        assertNull(presenter.errorMessage);
        assertNotSame(originalPlan, dataAccess.savedPlan);
        assertEquals("meal-1", updatedMeal.getId());
        assertEquals(1, updatedMeal.getPortions().size());
        assertEquals(50,
                updatedMeal.getPortions().get(0).getQuantityGrams());
        assertEquals(100, presenter.outputData.getCalories());
        assertEquals(5, presenter.outputData.getProtein());
        assertEquals(2, originalPlan.getMealBySlotId(SLOT_ID)
                .getPortions().size());
    }

    @Test
    void removingLastPortionKeepsEmptyMealAndId() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        FakePresenter presenter = new FakePresenter();

        new RemovePlannedPortionInteractor(dataAccess, presenter)
                .execute(new RemovePlannedPortionInputData(
                        DATE, SLOT_ID, 0));

        PlannedMeal meal =
                dataAccess.savedPlan.getMealBySlotId(SLOT_ID);
        assertNotNull(meal);
        assertEquals("meal-1", meal.getId());
        assertTrue(meal.getPortions().isEmpty());
        assertEquals(0, presenter.outputData.getCalories());
    }

    @Test
    void rejectsIndexOutsideTheMeal() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        FakePresenter presenter = new FakePresenter();

        new RemovePlannedPortionInteractor(dataAccess, presenter)
                .execute(new RemovePlannedPortionInputData(
                        DATE, SLOT_ID, 1));

        assertEquals("The selected food portion does not exist.",
                presenter.errorMessage);
        assertNull(presenter.outputData);
        assertEquals(0, dataAccess.saveCount);
    }

    @Test
    void failedSaveLeavesOriginalPlanUnchanged() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        DailyMealPlan originalPlan = dataAccess.savedPlan;
        dataAccess.failSave = true;
        FakePresenter presenter = new FakePresenter();

        new RemovePlannedPortionInteractor(dataAccess, presenter)
                .execute(new RemovePlannedPortionInputData(
                        DATE, SLOT_ID, 0));

        assertNull(presenter.outputData);
        assertNotNull(presenter.errorMessage);
        assertSame(originalPlan, dataAccess.savedPlan);
        assertEquals(1, originalPlan.getMealBySlotId(SLOT_ID)
                .getPortions().size());
    }

    private static class FakeDataAccess
            implements PlannedMealDataAccessInterface {

        private final FoodItem food = new FoodItem(
                "food-1", "Oats",
                new NutritionTotals(200, 10, 30, 5));
        private final MealSchedule schedule =
                new MealSchedule(List.of(
                        new MealSlot(SLOT_ID, "Breakfast")));

        private DailyMealPlan savedPlan =
                new DailyMealPlan("plan-1", DATE);
        private boolean failSave;
        private int saveCount;

        FakeDataAccess() {
            PlannedMeal meal =
                    new PlannedMeal("meal-1", SLOT_ID);
            meal.addPortion(FoodPortion.from(food, 100));
            savedPlan.addMeal(meal);
        }

        @Override
        public DailyMealPlan findPlanByDate(LocalDate date) {
            return DATE.equals(date) ? savedPlan : null;
        }

        @Override
        public MealSchedule findScheduleByPlanId(String planId) {
            return savedPlan.getId().equals(planId)
                    ? schedule : null;
        }

        @Override
        public FoodItem findFoodById(String foodId) {
            return food.getId().equals(foodId) ? food : null;
        }

        @Override
        public List<FoodItem> findAllFoods() {
            return List.of(food);
        }

        @Override
        public void saveUpdatedPlan(DailyMealPlan plan)
                throws PlannedMealDataAccessException {
            if (failSave) {
                throw new PlannedMealDataAccessException(
                        "Simulated save failure.");
            }
            savedPlan = plan;
            saveCount++;
        }
    }

    private static class FakePresenter
            implements RemovePlannedPortionOutputBoundary {

        private RemovePlannedPortionOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                RemovePlannedPortionOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
