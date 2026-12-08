package use_case.meal_generator.save_generated_dish;

import use_case.meal_generator.save_generated_dish.SaveGeneratedDishOutputData.MealSlotChoices;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishOutputData.SaveResult;

/** Presents meal-slot choices and the result of saving a dish. */
public interface SaveGeneratedDishOutputBoundary {
    void prepareMealSlotChoices(MealSlotChoices choices);

    void prepareSaveResult(SaveResult result);
}
