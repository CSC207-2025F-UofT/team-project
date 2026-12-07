package use_case.actual_meal.actual_portion.remove_actual_portion;

import java.time.LocalDate;

/** Operations for choosing and removing one consumed food portion. */
public interface RemoveActualPortionInputBoundary {
    void loadOptions(LocalDate date, String slotId);

    void execute(RemoveActualPortionInputData inputData);
}
