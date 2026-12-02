package interface_adapter.view_recipe_details;

import java.util.ArrayList;
import java.util.List;
import use_case.view_recipe_details.IngredientDetail;
import use_case.view_recipe_details.ViewRecipeDetailsOutputBoundary;
import use_case.view_recipe_details.ViewRecipeDetailsOutputData;

/**
 * The Presenter for the View Recipe Details use case. Turns the interactor's
 * result into the details pop-up's state.
 */
public class ViewRecipeDetailsPresenter implements ViewRecipeDetailsOutputBoundary {

    private final RecipeDetailsViewModel recipeDetailsViewModel;

    /**
     * Creates the presenter.
     *
     * @param recipeDetailsViewModel the view model behind the details pop-up
     */
    public ViewRecipeDetailsPresenter(RecipeDetailsViewModel recipeDetailsViewModel) {
        this.recipeDetailsViewModel = recipeDetailsViewModel;
    }

    /**
     * Fills the state with the recipe's details and clears any old error.
     *
     * @param outputData the recipe's details
     */
    @Override
    public void prepareSuccessView(ViewRecipeDetailsOutputData outputData) {
        final RecipeDetailsState state = recipeDetailsViewModel.getState();
        state.setName(outputData.getName());
        state.setCategory(outputData.getCategory());
        state.setImageUrl(outputData.getImageUrl());
        state.setInstructions(outputData.getInstructions());
        state.setServings(outputData.getServings());
        state.setNotes(outputData.getNotes());
        state.setSaved(outputData.isSaved());

        final List<String> lines = new ArrayList<>();
        for (IngredientDetail row : outputData.getIngredients()) {
            lines.add(formatIngredientLine(row));
        }
        state.setIngredientLines(lines);

        state.setErrorMessage(null);
        recipeDetailsViewModel.notifyStateChanged();
    }

    /**
     * Shows why the details could not be loaded. Leaves the other fields as
     * they are; the pop-up shows only the message.
     *
     * @param errorMessage why the details could not be loaded
     */
    @Override
    public void prepareFailView(String errorMessage) {
        recipeDetailsViewModel.getState().setErrorMessage(errorMessage);
        recipeDetailsViewModel.notifyStateChanged();
    }

    /**
     * Turns one ingredient row into a line such as "3/4 cup Soy Sauce". A blank
     * or missing measure gives the name alone.
     *
     * @param row the ingredient row
     * @return the line to show
     */
    private String formatIngredientLine(IngredientDetail row) {
        final String measure = row.getMeasure();
        if (measure == null || measure.isBlank()) {
            return row.getName();
        }
        return measure.trim() + " " + row.getName();
    }
}
