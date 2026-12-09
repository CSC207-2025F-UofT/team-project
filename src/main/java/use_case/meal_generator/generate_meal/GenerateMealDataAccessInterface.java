package use_case.meal_generator.generate_meal;

import entity.FoodItem;

import java.util.List;

/** Defines the Food Bank queries required by the Meal Generator use case. */
public interface GenerateMealDataAccessInterface {
    /**
     * Retrieves the current Food Bank items used to populate ingredient choices.
     *
     * @return the list of current Food Bank items
     */
    List<FoodItem> getAllFoods();

    /** Returns the current food, or null if its ID is absent. */
    FoodItem getFoodById(String foodId);
}
