package use_case.actual_meal.actual_portion.add_actual_portion;

/** Presents choices, success, or failure without depending on Swing. */
public interface AddActualPortionOutputBoundary {
    /**
     * Supplies Food Bank items available to record.
     *
     * @param outputData selectable foods
     */
    void prepareFoodsView(AddActualPortionOptionsOutputData outputData);

    /**
     * Reports the food and slot after the portion is saved.
     *
     * @param outputData saved portion summary
     */
    void prepareSuccessView(AddActualPortionOutputData outputData);

    /**
     * Reports invalid input or a read or save failure.
     *
     * @param message explanation for the user
     */
    void prepareFailView(String message);
}
