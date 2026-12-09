package use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot;

/** Removes a slot from a daily plan's schedule. */
public interface RemoveMealSlotInputBoundary {
    /**
     * Removes the slot and its planned meal while leaving Actual meals intact.
     *
     * @param inputData date and ID of the slot to remove
     */
    void execute(RemoveMealSlotInputData inputData);
}
