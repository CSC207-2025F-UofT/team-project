package use_case.actual_meal.actual_meal_slot.add_actual_meal_slot;

public interface AddActualMealSlotOutputBoundary {
    void prepareSuccessView(AddActualMealSlotOutputData outputData);

    void prepareFailView(String errorMessage);
}