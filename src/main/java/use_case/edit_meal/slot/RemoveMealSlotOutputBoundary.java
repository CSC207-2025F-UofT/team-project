package use_case.edit_meal.slot;

public interface RemoveMealSlotOutputBoundary {
    void prepareSuccessView(MealSlotUpdateOutputData outputData);

    void prepareFailView(String errorMessage);
}
