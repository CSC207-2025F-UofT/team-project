package use_case.actual_meal.actual_portion.add_actual_portion;

/** Operations needed to add a consumed food portion. */
public interface AddActualPortionInputBoundary {
    /** Loads available Food Bank items for the add-portion choice. */
    void loadFoods();

    /**
     * Records a food and quantity in an existing Actual meal slot.
     *
     * @param inputData date, slot, food, and quantity in grams
     */
    void execute(AddActualPortionInputData inputData);
}
