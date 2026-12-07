package interface_adapter.planned_meal.planned_meal_slot;

import use_case.planned_meal.planned_meal_slot.add_planned_meal_slot.AddMealSlotOutputBoundary;
import use_case.planned_meal.planned_meal_slot.MealSlotUpdateOutputData;
import use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemoveMealSlotOutputBoundary;

import java.util.Objects;

/** Publishes add and remove slot results for the Daily Summary view. */
public final class PlannedMealSlotPresenter
        implements AddMealSlotOutputBoundary, RemoveMealSlotOutputBoundary {
    private final PlannedMealSlotViewModel viewModel;

    public PlannedMealSlotPresenter(PlannedMealSlotViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareSuccessView(MealSlotUpdateOutputData outputData) {
        viewModel.update("Meal slots updated.", true);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.update(errorMessage, false);
    }
}
