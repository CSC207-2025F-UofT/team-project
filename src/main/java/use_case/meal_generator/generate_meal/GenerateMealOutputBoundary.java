package use_case.meal_generator.generate_meal;

import java.util.function.BooleanSupplier;
import use_case.meal_generator.generate_meal.recipe_search.RecipeNutrition;

/** Defines how the use case reports ingredient choices, recipe results, and failures. */
public interface GenerateMealOutputBoundary {
    void prepareIngredientChoices(GenerateMealOutputData.IngredientChoices choices);

    void prepareSuccessView(GenerateMealOutputData result, BooleanSupplier isCurrent);

    void prepareFailView(RecipeFailureReason reason, BooleanSupplier isCurrent);

    void prepareIngredientCorrection(int recipeIndex, RecipeNutrition previous,
                                     GenerateMealOutputData.Recipe recipe, String message);

    enum RecipeFailureReason {
        INVALID_REQUEST,
        INVALID_INGREDIENT_SELECTION,
        INVALID_TARGET,
        STALE_FOOD_SELECTION,
        SEARCH_FAILED
    }
}
