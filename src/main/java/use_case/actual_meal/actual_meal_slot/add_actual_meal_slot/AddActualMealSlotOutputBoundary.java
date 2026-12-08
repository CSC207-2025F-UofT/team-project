package use_case.actual_meal.actual_meal_slot.add_actual_meal_slot;

/** Presents the outcome of creating an Actual meal slot. */
public interface AddActualMealSlotOutputBoundary {
    /**
     * Reports the saved slot, including its generated ID.
     *
     * @param outputData details of the newly created slot
     */
    void prepareSuccessView(AddActualMealSlotOutputData outputData);

    /**
     * Reports invalid input or a storage failure.
     *
     * @param errorMessage explanation for the user
     */
    void prepareFailView(String errorMessage);
}
