package use_case.meal_generator;

import entity.FoodItem;

import java.util.List;

public interface MealGeneratorFoodDataAccessInterface {
    List<FoodItem> getAllFoods();

    /** Returns the current food, or null if its ID is absent. */
    FoodItem getFoodById(String foodId);
}
