package use_case.meal_generator.save_generated_dish;

import java.time.LocalDate;

/** Loads existing slots and saves a generated dish in the chosen slot. */
public interface SaveGeneratedDishInputBoundary {
    /**
     * Loads the existing meal slots for the selected date.
     * Reports a validation message if the date is in the past.
     *
     * @param date the date of the meal plan
     */
    void loadMealSlots(LocalDate date);

    void execute(SaveGeneratedDishInputData input);
}
