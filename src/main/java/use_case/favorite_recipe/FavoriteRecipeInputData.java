package use_case.favorite_recipe;

public class FavoriteRecipeInputData {

    private final String recipeId;
    private final String recipeName;

    public FavoriteRecipeInputData(String recipeId,
                                   String recipeName) {
        this.recipeId = recipeId;
        this.recipeName = recipeName;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public String getRecipeName() {
        return recipeName;
    }
}
