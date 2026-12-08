package use_case.actual_meal.actual_portion.change_actual_portion;

/** Presents choices and the result of changing consumed grams. */
public interface ChangeActualPortionOutputBoundary {
    /**
     * Supplies portions available to edit in the selected slot.
     *
     * @param outputData selectable portions
     */
    void prepareOptionsView(ChangeActualPortionOptionsOutputData outputData);

    /**
     * Reports the updated food and quantity after saving.
     *
     * @param outputData updated portion summary
     */
    void prepareSuccessView(ChangeActualPortionOutputData outputData);

    /**
     * Reports invalid input or a storage failure.
     *
     * @param message explanation for the user
     */
    void prepareFailView(String message);
}
