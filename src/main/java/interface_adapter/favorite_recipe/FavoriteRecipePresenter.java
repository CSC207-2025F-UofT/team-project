package interface_adapter.favorite_recipe;

import use_case.favorite_recipe.FavoriteRecipeOutputBoundary;
import use_case.favorite_recipe.FavoriteRecipeOutputData;

public class FavoriteRecipePresenter
        implements FavoriteRecipeOutputBoundary {

    private final FavoriteRecipeViewModel viewModel;

    public FavoriteRecipePresenter(
            FavoriteRecipeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            FavoriteRecipeOutputData outputData) {

        FavoriteRecipeState state = viewModel.getState();

        state.setFavorites(outputData.getFavorites());
        state.setMessage(outputData.getMessage());
        state.setErrorMessage(null);

        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        FavoriteRecipeState state = viewModel.getState();

        state.setMessage("");
        state.setErrorMessage(errorMessage);

        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }
}

