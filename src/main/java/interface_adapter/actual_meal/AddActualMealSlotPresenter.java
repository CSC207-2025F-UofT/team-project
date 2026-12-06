package interface_adapter.actual_meal;

import use_case.actual_meal.slot.AddActualMealSlotOutputBoundary;
import use_case.actual_meal.slot.AddActualMealSlotOutputData;

import java.util.Objects;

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