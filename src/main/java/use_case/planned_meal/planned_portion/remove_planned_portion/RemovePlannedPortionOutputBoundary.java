package use_case.planned_meal.planned_portion.remove_planned_portion;

/** Presents the result of removing a Planned food portion. */
public interface RemovePlannedPortionOutputBoundary {
    /**
     * Reports the remaining nutrition of the affected meal.
     *
     * @param outputData updated meal nutrition
     */
    void prepareSuccessView(RemovePlannedPortionOutputData outputData);

    /**
     * Reports invalid input or a storage failure.
     *
     * @param errorMessage explanation for the user
     */
    void prepareFailView(String errorMessage);
}
