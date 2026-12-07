package use_case.planned_meal.planned_meal_slot.add_planned_meal_slot;

import use_case.planned_meal.planned_meal_slot.MealSlotUpdateOutputData;

public interface AddMealSlotOutputBoundary {
    void prepareSuccessView(MealSlotUpdateOutputData outputData);

    void prepareFailView(String errorMessage);
}
