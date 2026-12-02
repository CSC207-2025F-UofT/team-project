package use_case.favorite_recipe;

public interface FavoriteRecipeInputBoundary {

    void save(FavoriteRecipeInputData inputData);

    void remove(String recipeId);

    void refresh();
}
