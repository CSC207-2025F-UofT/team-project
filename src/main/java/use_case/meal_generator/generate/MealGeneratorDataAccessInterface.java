package use_case.meal_generator.generate;

import entity.FoodItem;

import java.util.List;

/** Defines the Food Bank queries required by the Meal Generator use case. */
public interface MealGeneratorDataAccessInterface {
    List<FoodItem> getAllFoods();

    /** Returns the current food, or null if its ID is absent. */
    FoodItem getFoodById(String foodId);
}
