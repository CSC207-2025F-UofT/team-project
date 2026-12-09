package use_case.planned_meal.planned_portion.remove_planned_portion;

/** Removes one food portion from a Planned meal. */
public interface RemovePlannedPortionInputBoundary {
    /**
     * Removes the selected portion while retaining the meal slot.
     *
     * @param inputData date, slot, and portion index
     */
    void execute(RemovePlannedPortionInputData inputData);
}
