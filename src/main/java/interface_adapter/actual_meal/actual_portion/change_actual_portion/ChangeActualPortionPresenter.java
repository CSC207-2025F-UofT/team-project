package interface_adapter.actual_meal.actual_portion.change_actual_portion;

import use_case.actual_meal.ActualPortionOption;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionOptionsOutputData;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionOutputBoundary;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Converts an Actual portion edit into view choices and feedback. */
public final class ChangeActualPortionPresenter implements ChangeActualPortionOutputBoundary {
    private final ChangeActualPortionViewModel viewModel;

    public ChangeActualPortionPresenter(ChangeActualPortionViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareOptionsView(ChangeActualPortionOptionsOutputData outputData) {
        List<ChangeActualPortionViewModel.PortionOption> options = new ArrayList<>();
        for (ActualPortionOption portion : outputData.getPortions()) {
            options.add(new ChangeActualPortionViewModel.PortionOption(
                    portion.getRecordedMealId(), portion.getPortionIndex(),
                    portion.getFoodName(), portion.getGrams()));
        }
        viewModel.showOptions(options);
    }

    @Override
    public void prepareSuccessView(ChangeActualPortionOutputData outputData) {
        viewModel.showResult(String.format(Locale.US,
                "%s in %s updated to %.1f g.", outputData.getFoodName(),
                outputData.getSlotName(), outputData.getGrams()), true);
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.showResult(message, false);
    }
}
