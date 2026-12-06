package use_case.actual_meal.slot;

public interface AddActualMealSlotOutputBoundary {
    void prepareSuccessView(AddActualMealSlotOutputData outputData);

    void prepareFailView(String errorMessage);
}