package use_case.view_recipe_details;

/**
 * The input data for the View Recipe Details use case: which recipe to show.
 */
public class ViewRecipeDetailsInputData {

    private final String apiId;

    /**
     * Creates the input data for one lookup.
     *
     * @param apiId the TheMealDB id of the recipe
     */
    public ViewRecipeDetailsInputData(String apiId) {
        this.apiId = apiId;
    }

    /**
     * Returns the TheMealDB id of the recipe.
     *
     * @return the recipe's apiId
     */
    public String getApiId() {
        return apiId;
    }
}
