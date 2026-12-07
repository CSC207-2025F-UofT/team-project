package interface_adapter.edit_planned_meal;

import interface_adapter.meal_planning.AddPlannedMealViewModel;
import use_case.edit_meal.swap.SwapPlannedMealsOutputBoundary;
import use_case.edit_meal.swap.SwapPlannedMealsOutputData;

import java.util.Locale;
import java.util.Objects;

public class SwapPlannedMealsPresenter implements SwapPlannedMealsOutputBoundary {
    private final AddPlannedMealViewModel viewModel;

    public SwapPlannedMealsPresenter(AddPlannedMealViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareSuccessView(SwapPlannedMealsOutputData outputData) {
        viewModel.update(String.format(Locale.US,
                "Meals swapped.%s First %.1f kcal · Second %.1f kcal · Day %.1f kcal",
                outputData.areCaloriesComplete() ? "" : " Partial calorie totals.",
                outputData.getFirstMealCalories(), outputData.getSecondMealCalories(),
                outputData.getDailyCalories()), true);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.update(errorMessage, false);
    }
}
