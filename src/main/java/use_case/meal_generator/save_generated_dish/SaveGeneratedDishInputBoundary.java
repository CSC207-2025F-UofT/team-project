package use_case.meal_generator.save_generated_dish;

import java.time.LocalDate;

/** Loads existing slots and saves a generated dish in the chosen slot. */
public interface SaveGeneratedDishInputBoundary {
    void loadMealSlots(LocalDate date);

    void execute(SaveGeneratedDishInputData input);
}
