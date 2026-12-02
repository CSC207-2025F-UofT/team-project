package interface_adapter.favorite_recipe;

import use_case.favorite_recipe.FavoriteRecipeInputBoundary;
import use_case.favorite_recipe.FavoriteRecipeInputData;

public class FavoriteRecipeController {

    private final FavoriteRecipeInputBoundary interactor;

    public FavoriteRecipeController(
            FavoriteRecipeInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void save(String recipeId, String recipeName) {

        FavoriteRecipeInputData inputData =
                new FavoriteRecipeInputData(
                        recipeId, recipeName);

        interactor.save(inputData);
    }

    public void remove(String recipeId) {
        interactor.remove(recipeId);
    }

    public void refresh() {
        interactor.refresh();
    }
}
