package use_case.favorite_recipe;

public class FavoriteRecipeInteractor
        implements FavoriteRecipeInputBoundary {

    private final FavoriteRecipeDataAccessInterface favoriteDAO;
    private final FavoriteRecipeOutputBoundary presenter;

    public FavoriteRecipeInteractor(
            FavoriteRecipeDataAccessInterface favoriteDAO,
            FavoriteRecipeOutputBoundary presenter) {

        this.favoriteDAO = favoriteDAO;
        this.presenter = presenter;
    }

    @Override
    public void save(FavoriteRecipeInputData inputData) {

        String id = inputData.getRecipeId();
        String name = inputData.getRecipeName();

        if (id == null || id.isBlank()
                || name == null || name.isBlank()) {
            presenter.prepareFailView("Invalid recipe.");
            return;
        }

        try {
            if (favoriteDAO.exists(id)) {
                presenter.prepareFailView(
                        "Recipe is already in favorites.");
                return;
            }

            favoriteDAO.save(id, name);

            presenter.prepareSuccessView(
                    new FavoriteRecipeOutputData(
                            favoriteDAO.getAll(),
                            "Recipe added to favorites."));

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to save recipe.");
        }
    }

    @Override
    public void remove(String recipeId) {

        try {
            if (!favoriteDAO.exists(recipeId)) {
                presenter.prepareFailView(
                        "Recipe is not in favorites.");
                return;
            }

            favoriteDAO.remove(recipeId);

            presenter.prepareSuccessView(
                    new FavoriteRecipeOutputData(
                            favoriteDAO.getAll(),
                            "Recipe removed from favorites."));

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to remove recipe.");
        }
    }

    @Override
    public void refresh() {

        try {
            presenter.prepareSuccessView(
                    new FavoriteRecipeOutputData(
                            favoriteDAO.getAll(), ""));

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load favorites.");
        }
    }
}
