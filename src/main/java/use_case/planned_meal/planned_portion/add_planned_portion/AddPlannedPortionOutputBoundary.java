package use_case.planned_meal.planned_portion.add_planned_portion;

import use_case.planned_meal.LoadPlannedPortionsOutputData;

/** Presents selectable options, current portions, and the add result. */
public interface AddPlannedPortionOutputBoundary {
    /**
     * Reports the updated meal nutrition after the portion is saved.
     *
     * @param outputData updated meal identity and nutrition
     */
    void prepareSuccessView(AddPlannedPortionOutputData outputData);

    /**
     * Reports invalid input or a storage failure.
     *
     * @param errorMessage explanation for the user
     */
    void prepareFailView(String errorMessage);

    /**
     * Supplies scheduled slots and Food Bank choices.
     *
     * @param outputData selectable slots and foods
     */
    void prepareOptionsView(AddPlannedPortionOptionsOutputData outputData);

    /**
     * Supplies the portions currently in a selected slot.
     *
     * @param outputData date, slot, and portion choices
     */
    void preparePortionsView(LoadPlannedPortionsOutputData outputData);
}
