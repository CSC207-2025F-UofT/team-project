package use_case.actual_meal.actual_portion.change_actual_portion;

import java.time.LocalDate;

/** Operations for selecting and resizing a consumed food portion. */
public interface ChangeActualPortionInputBoundary {
    /**
     * Lists portions in one Actual slot, including duplicate foods.
     *
     * @param date date of the food log
     * @param slotId Actual slot whose portions are listed
     */
    void loadOptions(LocalDate date, String slotId);

    /**
     * Changes a portion's grams and scales its saved nutrition snapshot.
     *
     * @param inputData identifies the portion and its new quantity
     */
    void execute(ChangeActualPortionInputData inputData);
}
