package use_case.favorite_recipe;

import java.util.Map;

public interface FavoriteRecipeDataAccessInterface {

    boolean exists(String recipeId);

    void save(String recipeId, String recipeName);

    void remove(String recipeId);

    Map<String, String> getAll();
}
