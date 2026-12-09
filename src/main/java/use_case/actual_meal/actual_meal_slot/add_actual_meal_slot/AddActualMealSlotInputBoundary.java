package use_case.actual_meal.actual_meal_slot.add_actual_meal_slot;

/** Creates Actual meal slots independently of the Planned meal schedule. */
public interface AddActualMealSlotInputBoundary {
    /**
     * Adds a named slot to the food log for the selected date.
     *
     * @param inputData date and proposed slot name
     */
    void execute(AddActualMealSlotInputData inputData);
}
