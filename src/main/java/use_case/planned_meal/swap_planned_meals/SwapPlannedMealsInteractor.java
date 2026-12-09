package use_case.planned_meal.swap_planned_meals;

import entity.DailyMealPlan;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.NutritionTotals;
import entity.PlannedMeal;
import use_case.planned_meal.PlannedMealDataAccessException;
import use_case.planned_meal.PlannedMealDataAccessInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Exchanges the portions in two scheduled Planned meal slots.
 * An occupied slot can move into an empty one; two empty slots are a no-op.
 * Slot IDs, names, order, and the daily nutrition total stay unchanged.
 */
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
            List<FoodPortion> firstPortions = first == null ? List.of() : first.getPortions();
            List<FoodPortion> secondPortions = second == null ? List.of() : second.getPortions();
            if (firstPortions.isEmpty() && secondPortions.isEmpty()) {
                NutritionTotals total = storedPlan.getTotalNutrition();
                presenter.prepareSuccessView(new SwapPlannedMealsOutputData(
                        0, 0, total.getCalories(), total.isKnown(NutritionTotals.MISSING_CALORIES)));
                return;
            }

            List<PlannedMeal> updatedMeals = new ArrayList<>();
            for (PlannedMeal meal : storedPlan.getPlannedMeals()) {
                if (meal.getMealSlotId().equals(firstSlotId)) {
                    if (second == null) {
                        // The portions move to a newly created meal in the empty slot.
                        updatedMeals.add(new PlannedMeal(newMealId(storedPlan),
                                secondSlotId, firstPortions));
                    } else {
                        updatedMeals.add(new PlannedMeal(meal.getId(), firstSlotId,
                                secondPortions));
                    }
                } else if (meal.getMealSlotId().equals(secondSlotId)) {
                    if (first == null) {
                        updatedMeals.add(new PlannedMeal(newMealId(storedPlan),
                                firstSlotId, secondPortions));
                    } else {
                        updatedMeals.add(new PlannedMeal(meal.getId(), secondSlotId,
                                firstPortions));
                    }
                } else {
                    updatedMeals.add(new PlannedMeal(meal.getId(),
                            meal.getMealSlotId(), meal.getPortions()));
                }
            }
            DailyMealPlan updatedPlan = new DailyMealPlan(
                    storedPlan.getId(), storedPlan.getDate(), updatedMeals);
            dataAccess.saveUpdatedPlan(updatedPlan);
            NutritionTotals total = updatedPlan.getTotalNutrition();
            presenter.prepareSuccessView(new SwapPlannedMealsOutputData(
                    second == null ? 0 : second.getTotalNutrition().getCalories(),
                    first == null ? 0 : first.getTotalNutrition().getCalories(),
                    total.getCalories(), total.isKnown(NutritionTotals.MISSING_CALORIES)));
        } catch (PlannedMealDataAccessException exception) {
            presenter.prepareFailView("Unable to save the meal plan. Please try again.");
        }
    }

    /** Generates an unused meal ID when portions move into an empty slot. */
    private static String newMealId(DailyMealPlan plan) {
        String id;
        do {
            id = UUID.randomUUID().toString();
        } while (plan.getMealById(id) != null);
        return id;
    }
}
