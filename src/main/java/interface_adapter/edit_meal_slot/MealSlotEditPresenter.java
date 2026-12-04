package interface_adapter.edit_meal_slot;

import use_case.edit_meal.slot.AddMealSlotOutputBoundary;
import use_case.edit_meal.slot.MealSlotUpdateOutputData;
import use_case.edit_meal.slot.RemoveMealSlotOutputBoundary;

import java.util.Objects;

/** Publishes add and remove slot results for the Daily Summary view. */
public final class MealSlotEditPresenter
        implements AddMealSlotOutputBoundary, RemoveMealSlotOutputBoundary {
    private final MealSlotEditViewModel viewModel;

    public MealSlotEditPresenter(MealSlotEditViewModel viewModel) {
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
