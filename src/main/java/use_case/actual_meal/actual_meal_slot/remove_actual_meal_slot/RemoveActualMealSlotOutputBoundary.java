package use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.ActualMealSlotOption;

import java.util.List;

/** Presents removable slots and the result of a removal request. */
public interface RemoveActualMealSlotOutputBoundary {
    /**
     * Supplies the current Actual slot choices.
     *
     * @param options slots in the selected food log
     */
    void prepareOptions(List<ActualMealSlotOption> options);

    /**
     * Reports the slot that was removed.
     *
     * @param outputData date and identity of the removed slot
     */
    void prepareSuccessView(RemoveActualMealSlotOutputData outputData);

    /**
     * Reports invalid input or a storage failure.
     *
     * @param errorMessage explanation for the user
     */
    void prepareFailView(String errorMessage);
}
