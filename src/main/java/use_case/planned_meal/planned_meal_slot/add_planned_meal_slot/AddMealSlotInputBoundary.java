package use_case.planned_meal.planned_meal_slot.add_planned_meal_slot;

/** Adds an empty slot to the schedule of an existing daily plan. */
public interface AddMealSlotInputBoundary {
    /**
     * Inserts a named slot after the selected slot, or first in an empty schedule.
     *
     * @param inputData date, preceding slot ID, and new slot name
     */
    void execute(AddMealSlotInputData inputData);
}
