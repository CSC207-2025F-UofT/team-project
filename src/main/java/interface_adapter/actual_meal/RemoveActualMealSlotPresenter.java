package interface_adapter.actual_meal;

import use_case.actual_meal.slot.RemoveActualMealSlotOutputBoundary;
import use_case.actual_meal.slot.RemoveActualMealSlotOutputData;
import use_case.actual_meal.slot.ActualMealSlotOption;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Maps a remove-slot result to UI state. */
public final class RemoveActualMealSlotPresenter implements RemoveActualMealSlotOutputBoundary {
    private final RemoveActualMealSlotViewModel viewModel;

    public RemoveActualMealSlotPresenter(RemoveActualMealSlotViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareOptions(List<ActualMealSlotOption> options) {
        viewModel.setOptions(options.stream()
                .map(option -> new RemoveActualMealSlotViewModel.SlotOption(
                        option.getId(), option.getName()))
                .collect(Collectors.toList()));
    }

    @Override
    public void prepareSuccessView(RemoveActualMealSlotOutputData outputData) {
        viewModel.update("Actual meal slot removed.", true);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.update(errorMessage, false);
    }
}
