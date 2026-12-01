package use_case.meal_generator.generate;

/** Defines how the use case reports ingredient choices, recipe results, and failures. */
public interface MealGeneratorOutputBoundary {
    void prepareIngredientChoices(MealGeneratorOptionsOutputData choices);

    void prepareRecipeView(MealGeneratorOutputData result);

    void prepareRecipeFailure(String message);
}
