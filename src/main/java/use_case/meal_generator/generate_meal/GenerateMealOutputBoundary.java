package use_case.meal_generator.generate_meal;

/** Defines how the use case reports ingredient choices, recipe results, and failures. */
public interface GenerateMealOutputBoundary {
    void prepareIngredientChoices(GenerateMealOutputData.IngredientChoices choices);

    void prepareSuccessView(GenerateMealOutputData result);

    void prepareFailView(RecipeFailureReason reason);

    enum RecipeFailureReason {
        INVALID_REQUEST,
        INVALID_INGREDIENT_SELECTION,
        INVALID_TARGET,
        STALE_FOOD_SELECTION,
        SEARCH_FAILED
    }
}
