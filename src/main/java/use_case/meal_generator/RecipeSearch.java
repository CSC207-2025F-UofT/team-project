package use_case.meal_generator;

import entity.FoodItem;
import use_case.meal_generator.generate.MealGeneratorOutputData;

import java.io.IOException;
import java.util.List;

/** Defines the recipe search operation that the interactor calls after resolving food IDs. */
@FunctionalInterface
public interface RecipeSearch {
    MealGeneratorOutputData search(List<FoodItem> foods, double targetCalories, RecipeCuisine cuisine)
            throws IOException, InterruptedException;
}
