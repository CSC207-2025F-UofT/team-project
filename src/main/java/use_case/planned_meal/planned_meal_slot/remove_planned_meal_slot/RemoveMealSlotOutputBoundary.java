package use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot;

import use_case.planned_meal.planned_meal_slot.MealSlotUpdateOutputData;

public interface RemoveMealSlotOutputBoundary {
    void prepareSuccessView(MealSlotUpdateOutputData outputData);

    void prepareFailView(String errorMessage);
}
