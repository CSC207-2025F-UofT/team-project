package interface_adapter.actual_meal.actual_portion.remove_actual_portion;

import use_case.actual_meal.ActualPortionOption;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionOptionsOutputData;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionOutputBoundary;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Converts consumed portion choices and results into display state. */
public final class RemoveActualPortionPresenter implements RemoveActualPortionOutputBoundary {
    private final RemoveActualPortionViewModel viewModel;

    public RemoveActualPortionPresenter(RemoveActualPortionViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareOptionsView(RemoveActualPortionOptionsOutputData outputData) {
        List<RemoveActualPortionViewModel.PortionOption> options = new ArrayList<>();
        for (ActualPortionOption portion : outputData.getPortions()) {
            options.add(new RemoveActualPortionViewModel.PortionOption(
                    portion.getRecordedMealId(), portion.getPortionIndex(),
                    portion.getFoodName(), portion.getGrams()));
        }
        viewModel.showOptions(options);
    }

    @Override
    public void prepareSuccessView(RemoveActualPortionOutputData outputData) {
        viewModel.showResult(outputData.getFoodName() + " removed from "
                + outputData.getSlotName() + ".", true);
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.showResult(message, false);
    }
}
