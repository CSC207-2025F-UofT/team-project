package use_case.planned_meal.planned_portion.change_planned_portion;

/** Changes the quantity of one portion in a Planned meal. */
public interface ChangePlannedPortionInputBoundary {
    /**
     * Resizes the selected portion using its saved nutrition values.
     *
     * @param inputData date, slot, portion index, and new quantity in grams
     */
    void execute(ChangePlannedPortionInputData inputData);
}
