package use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot;

import entity.DailyMealPlan;
import entity.MealSchedule;
import entity.MealSlot;
import entity.PlannedMeal;
import use_case.planned_meal.PlannedMealDataAccessException;
import use_case.planned_meal.planned_meal_slot.MealSlotDataAccessInterface;
import use_case.planned_meal.planned_meal_slot.MealSlotUpdateOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Removes one slot and its planned meal without touching recorded meals. */
public final class RemoveMealSlotInteractor implements RemoveMealSlotInputBoundary {
    private final MealSlotDataAccessInterface dataAccess;
    private final RemoveMealSlotOutputBoundary presenter;

    public RemoveMealSlotInteractor(MealSlotDataAccessInterface dataAccess,
                                    RemoveMealSlotOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(RemoveMealSlotInputData inputData) {
        if (inputData == null || inputData.getDate() == null) {
            presenter.prepareFailView("Please select a date.");
            return;
        }
        if (inputData.getSlotId() == null || inputData.getSlotId().isBlank()) {
            presenter.prepareFailView("Please select a meal slot to remove.");
            return;
        }

        try {
            DailyMealPlan plan = dataAccess.findPlanByDate(inputData.getDate());
            if (plan == null) {
                presenter.prepareFailView("No meal plan exists for this date.");
                return;
            }
            MealSchedule schedule = dataAccess.findScheduleByPlanId(plan.getId());
            if (schedule == null || schedule.getSlotById(inputData.getSlotId()) == null) {
                presenter.prepareFailView("The selected meal slot does not exist.");
                return;
            }

            List<MealSlot> slots = new ArrayList<>(schedule.getSlots());
            slots.removeIf(slot -> slot.getId().equals(inputData.getSlotId()));
            List<PlannedMeal> meals = new ArrayList<>(plan.getPlannedMeals());
            meals.removeIf(meal -> meal.getMealSlotId().equals(inputData.getSlotId()));
            DailyMealPlan updatedPlan = new DailyMealPlan(plan.getId(), plan.getDate(), meals);
            dataAccess.saveUpdatedPlanAndSchedule(updatedPlan, new MealSchedule(slots));
            presenter.prepareSuccessView(new MealSlotUpdateOutputData(
                    updatedPlan.getDate(), inputData.getSlotId(), slots.size(),
                    updatedPlan.getTotalNutrition().getCalories()));
        } catch (PlannedMealDataAccessException exception) {
            presenter.prepareFailView("Unable to access the meal schedule. Please try again.");
        }
    }
}
