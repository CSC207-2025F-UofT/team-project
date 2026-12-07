package use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.ActualMealSlotOption;

import java.util.List;

public interface RemoveActualMealSlotOutputBoundary {
    void prepareOptions(List<ActualMealSlotOption> options);

    void prepareSuccessView(RemoveActualMealSlotOutputData outputData);

    void prepareFailView(String errorMessage);
}
