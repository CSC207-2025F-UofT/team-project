package use_case.planned_meal.planned_meal_slot.add_planned_meal_slot;

import use_case.planned_meal.planned_meal_slot.MealSlotUpdateOutputData;

/** Presents the result of adding a Planned meal slot. */
public interface AddMealSlotOutputBoundary {
    /**
     * Reports the updated slot count and daily calories after saving.
     *
     * @param outputData date, new slot ID, and updated totals
     */
    void prepareSuccessView(MealSlotUpdateOutputData outputData);

    /**
     * Reports invalid input or a storage failure.
     *
     * @param errorMessage explanation for the user
     */
    void prepareFailView(String errorMessage);
}
