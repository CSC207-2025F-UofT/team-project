package use_case.meal_generator;

public interface MealGeneratorOutputBoundary {
    void prepareRecipeView(RecipeSearchResult result);

    void prepareRecipeFailure(String message);
}
