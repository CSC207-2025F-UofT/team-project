package use_case.view_recipe_details;

import entity.Ingredient;
import entity.Recipe;
import java.util.ArrayList;
import java.util.List;
import use_case.common.RecipeServiceException;

/**
 * The interactor for the View Recipe Details use case. Shows the saved copy of
 * a recipe when there is one, so the user's edits appear; otherwise fetches the
 * recipe from the recipe service.
 */
public class ViewRecipeDetailsInteractor implements ViewRecipeDetailsInputBoundary {

    static final String LOAD_FAILED_MESSAGE = "Could not load this recipe's details.";

    private final ViewRecipeDetailsDataAccessInterface recipeDataAccess;
    private final ViewRecipeDetailsGateway recipeGateway;
    private final ViewRecipeDetailsOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param recipeDataAccess the user's saved-recipe collection
     * @param recipeGateway    where unsaved recipes come from
     * @param presenter        receives the success or fail result
     */
    public ViewRecipeDetailsInteractor(ViewRecipeDetailsDataAccessInterface recipeDataAccess,
                                       ViewRecipeDetailsGateway recipeGateway,
                                       ViewRecipeDetailsOutputBoundary presenter) {
        this.recipeDataAccess = recipeDataAccess;
        this.recipeGateway = recipeGateway;
        this.presenter = presenter;
    }

    /**
     * Shows the recipe's details, from the saved collection if it is saved,
     * otherwise from the recipe service.
     *
     * @param inputData which recipe to show
     */
    @Override
    public void execute(ViewRecipeDetailsInputData inputData) {
        final String apiId = inputData.getApiId();
        final Recipe savedRecipe = recipeDataAccess.getSavedRecipe(apiId);
        if (savedRecipe != null) {
            presenter.prepareSuccessView(buildOutputData(savedRecipe, true));
            return;
        }

        final Recipe fetchedRecipe;
        try {
            fetchedRecipe = recipeGateway.fetchById(apiId);
        } catch (RecipeServiceException e) {
            presenter.prepareFailView(LOAD_FAILED_MESSAGE);
            return;
        }
        presenter.prepareSuccessView(buildOutputData(fetchedRecipe, false));
    }

    /**
     * Copies a recipe into plain output values.
     *
     * @param recipe the recipe to show
     * @param saved  true if the recipe came from the saved collection
     * @return the output data for the presenter
     */
    private ViewRecipeDetailsOutputData buildOutputData(Recipe recipe, boolean saved) {
        final List<IngredientDetail> rows = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            rows.add(new IngredientDetail(ingredient.getName(), ingredient.getMeasure()));
        }
        return new ViewRecipeDetailsOutputData(recipe.getApiId(), recipe.getName(),
                recipe.getCategory(), recipe.getImageUrl(), recipe.getInstructions(),
                recipe.getServings(), recipe.getUserNotes(), saved, rows);
    }
}
