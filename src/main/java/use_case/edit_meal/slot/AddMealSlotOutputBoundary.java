package use_case.edit_meal.slot;

public interface AddMealSlotOutputBoundary {
    void prepareSuccessView(MealSlotUpdateOutputData outputData);

    void prepareFailView(String errorMessage);
}
