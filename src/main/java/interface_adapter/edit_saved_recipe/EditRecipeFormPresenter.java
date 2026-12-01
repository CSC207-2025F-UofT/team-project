package interface_adapter.edit_saved_recipe;

import interface_adapter.ViewManagerModel;
import interface_adapter.view_saved_recipes.ViewSavedRecipesViewModel;
import java.util.ArrayList;
import java.util.List;
import use_case.view_recipe_details.IngredientDetail;
import use_case.view_recipe_details.ViewRecipeDetailsOutputBoundary;
import use_case.view_recipe_details.ViewRecipeDetailsOutputData;

/**
 * A second presenter for the View Recipe Details use case: it fills the edit
 * form with a recipe's current values and switches to the edit screen. The
 * details pop-up will have its own presenter for the same use case.
 */
public class EditRecipeFormPresenter implements ViewRecipeDetailsOutputBoundary {

    private final EditSavedRecipeViewModel editSavedRecipeViewModel;
    private final ViewSavedRecipesViewModel viewSavedRecipesViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String editViewName;

    /**
     * Creates the presenter.
     *
     * @param editSavedRecipeViewModel  the view model behind the edit form
     * @param viewSavedRecipesViewModel the Saved Recipes view model, which shows load errors
     * @param viewManagerModel          switches the visible screen
     * @param editViewName              the card name of the edit screen
     */
    public EditRecipeFormPresenter(EditSavedRecipeViewModel editSavedRecipeViewModel,
                                   ViewSavedRecipesViewModel viewSavedRecipesViewModel,
                                   ViewManagerModel viewManagerModel,
                                   String editViewName) {
        this.editSavedRecipeViewModel = editSavedRecipeViewModel;
        this.viewSavedRecipesViewModel = viewSavedRecipesViewModel;
        this.viewManagerModel = viewManagerModel;
        this.editViewName = editViewName;
    }

    /**
     * Fills the edit form with the recipe's values, clears old messages, and
     * shows the edit screen.
     *
     * @param outputData the recipe's current details
     */
    @Override
    public void prepareSuccessView(ViewRecipeDetailsOutputData outputData) {
        final EditSavedRecipeState state = editSavedRecipeViewModel.getState();
        state.setApiId(outputData.getApiId());
        state.setRecipeName(outputData.getName());
        state.setNotes(outputData.getNotes());
        state.setServings(outputData.getServings());
        state.setIngredientNames(toNames(outputData.getIngredients()));
        state.setIngredientMeasures(toMeasures(outputData.getIngredients()));
        state.setSuccessMessage(null);
        state.setErrorMessage(null);
        editSavedRecipeViewModel.notifyStateChanged();

        viewManagerModel.setState(editViewName);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Shows the error on the Saved Recipes screen and stays there.
     *
     * @param errorMessage why the recipe could not be loaded
     */
    @Override
    public void prepareFailView(String errorMessage) {
        viewSavedRecipesViewModel.getState().setMessage(errorMessage);
        viewSavedRecipesViewModel.notifyStateChanged();
    }

    private List<String> toNames(List<IngredientDetail> rows) {
        final List<String> names = new ArrayList<>();
        for (IngredientDetail row : rows) {
            names.add(row.getName());
        }
        return names;
    }

    private List<String> toMeasures(List<IngredientDetail> rows) {
        final List<String> measures = new ArrayList<>();
        for (IngredientDetail row : rows) {
            measures.add(row.getMeasure());
        }
        return measures;
    }
}
