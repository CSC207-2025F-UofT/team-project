package interface_adapter.actual_meal;

import use_case.actual_meal.food.ActualPortionOption;
import use_case.actual_meal.food.RemoveActualFoodOptionsOutputData;
import use_case.actual_meal.food.RemoveActualFoodOutputBoundary;
import use_case.actual_meal.food.RemoveActualFoodOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Converts consumed portion choices and results into display state. */
public final class RemoveActualFoodPresenter implements RemoveActualFoodOutputBoundary {
    private final RemoveActualFoodViewModel viewModel;

    public RemoveActualFoodPresenter(RemoveActualFoodViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareOptionsView(RemoveActualFoodOptionsOutputData outputData) {
        List<RemoveActualFoodViewModel.PortionOption> options = new ArrayList<>();
        for (ActualPortionOption portion : outputData.getPortions()) {
            options.add(new RemoveActualFoodViewModel.PortionOption(
                    portion.getRecordedMealId(), portion.getPortionIndex(),
                    portion.getFoodName(), portion.getGrams()));
        }
        viewModel.showOptions(options);
    }

    @Override
    public void prepareSuccessView(RemoveActualFoodOutputData outputData) {
        viewModel.showResult(outputData.getFoodName() + " removed from "
                + outputData.getSlotName() + ".", true);
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.showResult(message, false);
    }
}
