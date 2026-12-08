package use_case.meal_generator.generate_meal;

import java.util.function.BooleanSupplier;
import use_case.meal_generator.generate_meal.recipe_search.RecipeNutrition;

/** Exposes the operations for loading ingredient choices and generating a recipe. */
public interface GenerateMealInputBoundary {
    void loadIngredients();

    void correctIngredient(GenerateMealInputData.IngredientCorrection correction);

    void skipMissingWeights(int recipeIndex, RecipeNutrition recipe);

    default void execute(GenerateMealInputData inputData) throws InterruptedException {
        execute(inputData, () -> true);
    }

    void execute(GenerateMealInputData inputData, BooleanSupplier isCurrent) throws InterruptedException;
}
