package interface_adapter.planned_meal.swap_planned_meals;

import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsOutputBoundary;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsOutputData;

import java.util.Locale;
import java.util.Objects;

/** Formats swapped meal and daily calorie totals for the shared view model. */
public class SwapPlannedMealsPresenter implements SwapPlannedMealsOutputBoundary {
    private final AddPlannedPortionViewModel viewModel;

    public SwapPlannedMealsPresenter(AddPlannedPortionViewModel viewModel) {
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
