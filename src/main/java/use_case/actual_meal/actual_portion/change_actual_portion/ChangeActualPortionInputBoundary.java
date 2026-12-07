package use_case.actual_meal.actual_portion.change_actual_portion;

import java.time.LocalDate;

/** Operations for selecting and resizing a consumed food portion. */
public interface ChangeActualPortionInputBoundary {
    void loadOptions(LocalDate date, String slotId);

    void execute(ChangeActualPortionInputData inputData);
}
