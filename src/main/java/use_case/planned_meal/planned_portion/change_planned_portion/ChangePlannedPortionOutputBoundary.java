package use_case.planned_meal.planned_portion.change_planned_portion;

/** Presents the result of changing a Planned portion's quantity. */
public interface ChangePlannedPortionOutputBoundary {
    /**
     * Reports the updated meal nutrition after saving.
     *
     * @param outputData updated meal identity and nutrition
     */
    void prepareSuccessView(ChangePlannedPortionOutputData outputData);

    /**
     * Reports invalid input or a storage failure.
     *
     * @param errorMessage explanation for the user
     */
    void prepareFailView(String errorMessage);
}
