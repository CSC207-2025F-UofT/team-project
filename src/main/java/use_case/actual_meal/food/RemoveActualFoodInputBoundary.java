package use_case.actual_meal.food;

import java.time.LocalDate;

/** Operations for choosing and removing one consumed food portion. */
public interface RemoveActualFoodInputBoundary {
    void loadOptions(LocalDate date, String slotId);

    void execute(RemoveActualFoodInputData inputData);
}
