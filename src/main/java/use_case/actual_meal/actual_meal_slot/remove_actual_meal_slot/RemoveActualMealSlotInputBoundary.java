package use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import java.time.LocalDate;

public interface RemoveActualMealSlotInputBoundary {
    void loadOptions(LocalDate date);

    void execute(RemoveActualMealSlotInputData inputData);
}
