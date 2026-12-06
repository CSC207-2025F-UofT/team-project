package use_case.meal_generator.search_recipe;

/** Runs the recipe search performed within meal generation. */
public interface SearchRecipeInputBoundary {
    /**
     * Reports one outcome to the caller before returning.
     *
     * @param inputData resolved Food Bank items and positive finite calorie target
     * @param outputBoundary callback for this request
     * @throws InterruptedException when the search is interrupted
     */
    void execute(SearchRecipeInputData inputData, SearchRecipeOutputBoundary outputBoundary)
            throws InterruptedException;
}
