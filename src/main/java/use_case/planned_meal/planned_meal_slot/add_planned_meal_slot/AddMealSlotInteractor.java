package use_case.planned_meal.planned_meal_slot.add_planned_meal_slot;

import entity.DailyMealPlan;
import entity.MealSchedule;
import entity.MealSlot;
import use_case.planned_meal.PlannedMealDataAccessException;
import use_case.planned_meal.planned_meal_slot.MealSlotDataAccessInterface;
import use_case.planned_meal.planned_meal_slot.MealSlotUpdateOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Adds a named slot immediately after a selected slot in one day's plan. */
public final class AddMealSlotInteractor implements AddMealSlotInputBoundary {
    private final MealSlotDataAccessInterface dataAccess;
    private final AddMealSlotOutputBoundary presenter;

    public AddMealSlotInteractor(MealSlotDataAccessInterface dataAccess,
                                 AddMealSlotOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(AddMealSlotInputData inputData) {
        if (inputData == null || inputData.getDate() == null) {
            presenter.prepareFailView("Please select a date.");
            return;
        }
        if (inputData.getName() == null || inputData.getName().isBlank()) {
            presenter.prepareFailView("Meal slot name cannot be empty.");
            return;
        }

        try {
            DailyMealPlan plan = dataAccess.findPlanByDate(inputData.getDate());
            if (plan == null) {
                presenter.prepareFailView("No meal plan exists for this date.");
                return;
            }
            MealSchedule schedule = dataAccess.findScheduleByPlanId(plan.getId());
            if (schedule == null) {
                presenter.prepareFailView("The meal schedule is missing.");
                return;
            }

            List<MealSlot> slots = new ArrayList<>(schedule.getSlots());
            int insertAt = 0;
            if (!slots.isEmpty()) {
                insertAt = indexOf(slots, inputData.getAfterSlotId()) + 1;
                if (insertAt == 0) {
                    presenter.prepareFailView("Select an existing meal slot to add after.");
                    return;
                }
            } else if (inputData.getAfterSlotId() != null
                    && !inputData.getAfterSlotId().isBlank()) {
                presenter.prepareFailView("The selected meal slot does not exist.");
                return;
            }

            MealSlot added = new MealSlot(UUID.randomUUID().toString(),
                    inputData.getName().strip());
            slots.add(insertAt, added);
            dataAccess.saveUpdatedPlanAndSchedule(plan, new MealSchedule(slots));
            presenter.prepareSuccessView(new MealSlotUpdateOutputData(
                    plan.getDate(), added.getId(), slots.size(),
                    plan.getTotalNutrition().getCalories()));
        } catch (PlannedMealDataAccessException exception) {
            presenter.prepareFailView("Unable to access the meal schedule. Please try again.");
        }
    }

    private static int indexOf(List<MealSlot> slots, String slotId) {
        for (int index = 0; index < slots.size(); index++) {
            if (slots.get(index).getId().equals(slotId)) {
                return index;
            }
        }
        return -1;
    }
}
