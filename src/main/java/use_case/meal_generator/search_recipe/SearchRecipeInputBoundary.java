package use_case.meal_generator.search_recipe;

/** Runs a recipe search and reports the outcome to the caller's output boundary. */
public interface SearchRecipeInputBoundary {
    /** Reports one outcome before returning, or propagates interruption to the caller. */
    void execute(SearchRecipeInputData inputData, SearchRecipeOutputBoundary outputBoundary)
            throws InterruptedException;
}
