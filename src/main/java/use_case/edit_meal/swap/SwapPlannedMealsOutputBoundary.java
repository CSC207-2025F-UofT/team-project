package use_case.edit_meal.swap;

public interface SwapPlannedMealsOutputBoundary {
    void prepareSuccessView(SwapPlannedMealsOutputData outputData);

    void prepareFailView(String errorMessage);
}
