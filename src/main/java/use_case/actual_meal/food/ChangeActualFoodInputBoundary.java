package use_case.actual_meal.food;

import java.time.LocalDate;

/** Operations for selecting and resizing a consumed food portion. */
public interface ChangeActualFoodInputBoundary {
    void loadOptions(LocalDate date, String slotId);

    void execute(ChangeActualFoodInputData inputData);
}
