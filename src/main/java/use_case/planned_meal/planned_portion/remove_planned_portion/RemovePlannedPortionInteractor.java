package use_case.planned_meal.planned_portion.remove_planned_portion;

import entity.DailyMealPlan;
import entity.MealSchedule;
import entity.NutritionTotals;
import entity.PlannedMeal;
import use_case.planned_meal.PlannedMealDataAccessException;
import use_case.planned_meal.PlannedMealDataAccessInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Removes one Planned portion without changing the slot or Actual meals. */
public class RemovePlannedPortionInteractor
        implements RemovePlannedPortionInputBoundary {

    private final PlannedMealDataAccessInterface dataAccess;
    private final RemovePlannedPortionOutputBoundary presenter;

    public RemovePlannedPortionInteractor(
            PlannedMealDataAccessInterface dataAccess,
            RemovePlannedPortionOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(RemovePlannedPortionInputData inputData) {
        if (inputData == null || inputData.getDate() == null) {
            presenter.prepareFailView("Please select a date.");
            return;
        }
        if (inputData.getMealSlotId() == null
                || inputData.getMealSlotId().isBlank()) {
            presenter.prepareFailView("Please select a meal slot.");
            return;
        }
        if (inputData.getPortionIndex() < 0) {
            presenter.prepareFailView("Please select a food portion.");
            return;
        }

        try {
            DailyMealPlan storedPlan =
                    dataAccess.findPlanByDate(inputData.getDate());
            if (storedPlan == null) {
                presenter.prepareFailView(
                        "No meal plan exists for this date.");
                return;
            }

            MealSchedule schedule =
                    dataAccess.findScheduleByPlanId(storedPlan.getId());
            if (schedule == null
                    || schedule.getSlotById(
                    inputData.getMealSlotId()) == null) {
                presenter.prepareFailView(
                        "The selected meal slot does not exist.");
                return;
            }

            DailyMealPlan updatedPlan = copyPlan(storedPlan);
            PlannedMeal meal = updatedPlan.getMealBySlotId(
                    inputData.getMealSlotId());
            if (meal == null) {
                presenter.prepareFailView(
                        "This meal slot has no planned meal.");
                return;
            }

            int index = inputData.getPortionIndex();
            if (index >= meal.getPortions().size()) {
                presenter.prepareFailView(
                        "The selected food portion does not exist.");
                return;
            }

            meal.removePortion(index);
            NutritionTotals totals = meal.getTotalNutrition();

            // Save the copy only after all checks and changes succeed.
            dataAccess.saveUpdatedPlan(updatedPlan);

            presenter.prepareSuccessView(
                    new RemovePlannedPortionOutputData(
                            totals.getCalories(),
                            totals.getProtein(),
                            totals.getCarbs(),
                            totals.getFat(),
                            totals.isComplete()));
        }
        catch (PlannedMealDataAccessException exception) {
            presenter.prepareFailView(
                    "Unable to save the planned meal. Please try again.");
        }
    }

    /** Copies meals before removal so a failed save leaves the loaded plan intact. */
    private DailyMealPlan copyPlan(DailyMealPlan original) {
        List<PlannedMeal> copiedMeals = new ArrayList<>();

        for (PlannedMeal meal : original.getPlannedMeals()) {
            copiedMeals.add(new PlannedMeal(
                    meal.getId(),
                    meal.getMealSlotId(),
                    meal.getPortions()));
        }

        return new DailyMealPlan(
                original.getId(), original.getDate(), copiedMeals);
    }
}
