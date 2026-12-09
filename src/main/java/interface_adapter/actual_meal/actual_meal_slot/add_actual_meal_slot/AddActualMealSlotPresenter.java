package interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot;

import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotOutputBoundary;
import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotOutputData;

import java.util.Objects;

/** Updates the Actual slot creation result shown by the view model. */
public final class AddActualMealSlotPresenter
        implements AddActualMealSlotOutputBoundary {
    private final AddActualMealSlotViewModel viewModel;

    public AddActualMealSlotPresenter(AddActualMealSlotViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareSuccessView(AddActualMealSlotOutputData outputData) {
        viewModel.update("Actual meal slot added.", true);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.update(errorMessage, false);
    }
}
