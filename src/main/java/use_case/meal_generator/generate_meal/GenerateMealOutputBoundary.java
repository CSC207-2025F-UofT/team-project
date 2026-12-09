package use_case.meal_generator.generate_meal;

import java.util.function.BooleanSupplier;
import use_case.meal_generator.generate_meal.recipe_search.RecipeNutrition;

/** Defines how the use case reports ingredient choices, recipe results, and failures. */
public interface GenerateMealOutputBoundary {
    void prepareIngredientChoices(GenerateMealOutputData.IngredientChoices choices);

    /**
     * Presents the generated recipes if the request is still current.
     *
     * @param result the recipe generation result
     * @param isCurrent checked immediately before updating the view
     */
    void prepareSuccessView(GenerateMealOutputData result, BooleanSupplier isCurrent);

    /**
     * Presents the generation failure if the request is still current.
     *
     * @param reason the reason generation failed
     * @param isCurrent checked immediately before updating the view
     */
    void prepareFailView(RecipeFailureReason reason, BooleanSupplier isCurrent);

    /**
     * Reports the result of editing an ingredient in a generated recipe.
     *
     * @param recipeIndex the index of the recipe in the displayed results
     * @param previous the recipe's nutrition snapshot before the correction
     * @param recipe the recalculated recipe, or {@code null} if the correction failed
     * @param message the failure message, or an empty string on success
     */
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
