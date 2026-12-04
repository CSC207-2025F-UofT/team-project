package use_case.view_recipe;

import entity.Ingredient;
import entity.Recipe;
import use_case.recipe.RecipeDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

public class ViewRecipeInteractor implements ViewRecipeInputBoundary {

    private final RecipeDataAccessInterface recipeDAO;
    private final ViewRecipeOutputBoundary outputBoundary;

    public ViewRecipeInteractor(
            RecipeDataAccessInterface recipeDAO,
            ViewRecipeOutputBoundary outputBoundary) {
        this.recipeDAO = recipeDAO;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(ViewRecipeInputData inputData) {
        String recipeId = inputData.getRecipeId();

        Recipe recipe;
        try {
            recipe = recipeDAO.getRecipeByID(recipeId);
        } catch (IllegalStateException exception) {
            outputBoundary.prepareFailView("Could not load the recipe. Please try again.");
            return;
        }

        if (recipe == null) {
            outputBoundary.prepareFailView("Recipe not found.");
            return;
        }

        List<String> ingredients = new ArrayList<>();
        List<String> measurements = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            ingredients.add(ingredient.getName());
            measurements.add(ingredient.getMeasurement());
        }

        ViewRecipeOutputData outputData = new ViewRecipeOutputData(
                recipe.getID(),
                recipe.getName(),
                recipe.getImageUrl(),
                recipe.getCategory(),
                ingredients,
                measurements,
                recipe.getInstructions());

        outputBoundary.prepareSuccessView(outputData);
    }
}