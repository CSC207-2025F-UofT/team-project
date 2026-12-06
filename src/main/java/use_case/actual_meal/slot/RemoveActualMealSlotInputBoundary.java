package use_case.actual_meal.slot;

import java.time.LocalDate;

public interface RemoveActualMealSlotInputBoundary {
    void loadOptions(LocalDate date);

    void execute(RemoveActualMealSlotInputData inputData);
}
