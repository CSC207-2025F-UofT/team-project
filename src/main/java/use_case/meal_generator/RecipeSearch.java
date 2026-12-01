package use_case.meal_generator;

import entity.FoodItem;

import java.io.IOException;
import java.util.List;

/** Finds and scales a recipe for the selected foods and calorie target. */
@FunctionalInterface
public interface RecipeSearch {
    MealGeneratorOutputData search(List<FoodItem> foods, double targetCalories, RecipeCuisine cuisine)
            throws IOException, InterruptedException;
}
