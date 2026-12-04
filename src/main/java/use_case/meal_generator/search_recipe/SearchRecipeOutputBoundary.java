package use_case.meal_generator.search_recipe;

/** Receives the outcome of one recipe search. */
public interface SearchRecipeOutputBoundary {
    void prepareSuccessView(SearchRecipeOutputData outputData);

    void prepareFailView(String errorMessage);
}
