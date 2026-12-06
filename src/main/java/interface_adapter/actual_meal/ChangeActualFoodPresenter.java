package interface_adapter.actual_meal;

import use_case.actual_meal.food.ActualPortionOption;
import use_case.actual_meal.food.ChangeActualFoodOptionsOutputData;
import use_case.actual_meal.food.ChangeActualFoodOutputBoundary;
import use_case.actual_meal.food.ChangeActualFoodOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Converts an Actual portion edit into view choices and feedback. */
public final class ChangeActualFoodPresenter implements ChangeActualFoodOutputBoundary {
    private final ChangeActualFoodViewModel viewModel;

    public ChangeActualFoodPresenter(ChangeActualFoodViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareOptionsView(ChangeActualFoodOptionsOutputData outputData) {
        List<ChangeActualFoodViewModel.PortionOption> options = new ArrayList<>();
        for (ActualPortionOption portion : outputData.getPortions()) {
            options.add(new ChangeActualFoodViewModel.PortionOption(
                    portion.getRecordedMealId(), portion.getPortionIndex(),
                    portion.getFoodName(), portion.getGrams()));
        }
        viewModel.showOptions(options);
    }

    @Override
    public void prepareSuccessView(ChangeActualFoodOutputData outputData) {
        viewModel.showResult(String.format(Locale.US,
                "%s in %s updated to %.1f g.", outputData.getFoodName(),
                outputData.getSlotName(), outputData.getGrams()), true);
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.showResult(message, false);
    }
}
