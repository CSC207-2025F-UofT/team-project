package use_case.search_recipes;

/**
 * Output boundary for the Search Recipes use case. The interactor calls this;
 * the presenter implements it.
 */
public interface SearchRecipesOutputBoundary {

    /**
     * Shows the recipes that matched the search. The list is empty when nothing
     * matched, and the results already on screen must then be cleared.
     *
     * @param outputData the matching recipes; may be empty
     */
    void prepareSuccessView(SearchRecipesOutputData outputData);

    /**
     * Shows why the search could not be done (blank search text or a service
     * failure). Results already on screen should stay.
     *
     * @param errorMessage a message for the user
     */
    void prepareFailView(String errorMessage);
}