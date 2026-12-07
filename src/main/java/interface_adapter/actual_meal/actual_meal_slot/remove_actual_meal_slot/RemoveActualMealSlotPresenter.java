package interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotOutputBoundary;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotOutputData;
import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.ActualMealSlotOption;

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
