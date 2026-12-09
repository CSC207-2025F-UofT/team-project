package use_case.planned_meal.swap_planned_meals;

/** Presents the result of swapping two Planned meal slots. */
public interface SwapPlannedMealsOutputBoundary {
    /**
     * Reports each slot's calories and the unchanged daily total.
     *
     * @param outputData nutrition after the swap
     */
    void prepareSuccessView(SwapPlannedMealsOutputData outputData);

    /**
     * Reports invalid slots or a storage failure.
     *
     * @param errorMessage explanation for the user
     */
    void prepareFailView(String errorMessage);
}
