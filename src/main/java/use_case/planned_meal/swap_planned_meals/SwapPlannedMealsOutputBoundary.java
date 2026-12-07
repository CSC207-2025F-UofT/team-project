package use_case.planned_meal.swap_planned_meals;

public interface SwapPlannedMealsOutputBoundary {
    void prepareSuccessView(SwapPlannedMealsOutputData outputData);

    void prepareFailView(String errorMessage);
}
