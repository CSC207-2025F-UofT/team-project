package use_case.meal_generator.generate;

/** Defines how the use case reports ingredient choices, recipe results, and failures. */
public interface MealGeneratorOutputBoundary {
    void prepareIngredientChoices(MealGeneratorOptionsOutputData choices);

    void prepareRecipeView(MealGeneratorOutputData result);

    void prepareRecipeFailure(RecipeFailureReason reason);

    enum RecipeFailureReason {
        INVALID_REQUEST,
        INVALID_INGREDIENT_SELECTION,
        INVALID_TARGET,
        STALE_FOOD_SELECTION,
        SEARCH_FAILED
    }
}
