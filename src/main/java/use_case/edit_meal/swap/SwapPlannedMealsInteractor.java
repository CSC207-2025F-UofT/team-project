package use_case.edit_meal.swap;

import entity.DailyMealPlan;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.PlannedMeal;
import use_case.edit_meal.PlannedMealDataAccessException;
import use_case.edit_meal.PlannedMealDataAccessInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SwapPlannedMealsInteractor implements SwapPlannedMealsInputBoundary {
    private final PlannedMealDataAccessInterface dataAccess;
    private final SwapPlannedMealsOutputBoundary presenter;

    public SwapPlannedMealsInteractor(PlannedMealDataAccessInterface dataAccess,
                                      SwapPlannedMealsOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(SwapPlannedMealsInputData inputData) {
        if (inputData == null || inputData.getDate() == null) {
            presenter.prepareFailView("Please select a date.");
            return;
        }
        String firstSlotId = inputData.getFirstSlotId();
        String secondSlotId = inputData.getSecondSlotId();
        if (firstSlotId == null || firstSlotId.isBlank()
                || secondSlotId == null || secondSlotId.isBlank()) {
            presenter.prepareFailView("Please select two meal slots.");
            return;
        }
        if (firstSlotId.equals(secondSlotId)) {
            presenter.prepareFailView("Select two different meal slots.");
            return;
        }

        try {
            DailyMealPlan storedPlan = dataAccess.findPlanByDate(inputData.getDate());
            if (storedPlan == null) {
                presenter.prepareFailView("No meal plan exists for this date.");
                return;
            }
            MealSchedule schedule = dataAccess.findScheduleByPlanId(storedPlan.getId());
            if (schedule == null || schedule.getSlotById(firstSlotId) == null
                    || schedule.getSlotById(secondSlotId) == null) {
                presenter.prepareFailView("The selected meal slot does not exist.");
                return;
            }
            PlannedMeal first = storedPlan.getMealBySlotId(firstSlotId);
            PlannedMeal second = storedPlan.getMealBySlotId(secondSlotId);
            if (first == null || second == null) {
                presenter.prepareFailView("Both meal slots must have a planned meal.");
                return;
            }

            List<PlannedMeal> updatedMeals = new ArrayList<>();
            for (PlannedMeal meal : storedPlan.getPlannedMeals()) {
                List<FoodPortion> portions = meal.getPortions();
                if (meal.getMealSlotId().equals(firstSlotId)) {
                    portions = second.getPortions();
                } else if (meal.getMealSlotId().equals(secondSlotId)) {
                    portions = first.getPortions();
                }
                updatedMeals.add(new PlannedMeal(meal.getId(), meal.getMealSlotId(), portions));
            }
            DailyMealPlan updatedPlan = new DailyMealPlan(
                    storedPlan.getId(), storedPlan.getDate(), updatedMeals);
            dataAccess.saveUpdatedPlan(updatedPlan);
            presenter.prepareSuccessView(new SwapPlannedMealsOutputData(
                    updatedPlan.getMealBySlotId(firstSlotId).getTotalNutrition().getCalories(),
                    updatedPlan.getMealBySlotId(secondSlotId).getTotalNutrition().getCalories(),
                    updatedPlan.getTotalNutrition().getCalories()));
        } catch (PlannedMealDataAccessException exception) {
            presenter.prepareFailView("Unable to save the meal plan. Please try again.");
        }
    }
}
