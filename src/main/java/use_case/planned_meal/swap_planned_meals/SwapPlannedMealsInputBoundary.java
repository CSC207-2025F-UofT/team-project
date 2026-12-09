package use_case.planned_meal.swap_planned_meals;

/** Exchanges Planned food portions between two slots on the same date. */
public interface SwapPlannedMealsInputBoundary {
    /**
     * Swaps the contents of two existing, distinct scheduled slots.
     *
     * @param inputData date and IDs of the two slots
     */
    void execute(SwapPlannedMealsInputData inputData);
}
