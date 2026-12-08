package use_case.actual_meal.actual_portion.remove_actual_portion;

import java.time.LocalDate;

/** Operations for choosing and removing one consumed food portion. */
public interface RemoveActualPortionInputBoundary {
    /**
     * Lists portions in one Actual slot, including duplicate foods.
     *
     * @param date date of the food log
     * @param slotId Actual slot whose portions are listed
     */
    void loadOptions(LocalDate date, String slotId);

    /**
     * Removes the selected portion and its meal if the meal becomes empty.
     *
     * @param inputData identifies the portion to remove
     */
    void execute(RemoveActualPortionInputData inputData);
}
