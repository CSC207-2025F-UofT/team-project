package use_case.favorite_recipe;

public interface FavoriteRecipeOutputBoundary {

    void prepareSuccessView(
            FavoriteRecipeOutputData outputData);

    void prepareFailView(String errorMessage);
}

