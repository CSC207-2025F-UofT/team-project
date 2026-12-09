package use_case.actual_meal.actual_portion.remove_actual_portion;

/** Presents portion choices and the result of removing a portion. */
public interface RemoveActualPortionOutputBoundary {
    /**
     * Supplies portions available to remove in the selected slot.
     *
     * @param outputData selectable portions
     */
    void prepareOptionsView(RemoveActualPortionOptionsOutputData outputData);

    /**
     * Reports the removed food after the log is saved.
     *
     * @param outputData removed portion summary
     */
    void prepareSuccessView(RemoveActualPortionOutputData outputData);

    /**
     * Reports invalid input or a storage failure.
     *
     * @param message explanation for the user
     */
    void prepareFailView(String message);
}
