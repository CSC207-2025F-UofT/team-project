package use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import java.time.LocalDate;

/** Lists removable Actual slots and removes a selected slot. */
public interface RemoveActualMealSlotInputBoundary {
    /**
     * Loads the Actual slot choices for a date.
     *
     * @param date date whose food log owns the slots
     */
    void loadOptions(LocalDate date);

    /**
     * Removes the slot and its recorded meals in one log save.
     * Planned slots and meals are unaffected.
     *
     * @param inputData date and ID of the slot to remove
     */
    void execute(RemoveActualMealSlotInputData inputData);
}
