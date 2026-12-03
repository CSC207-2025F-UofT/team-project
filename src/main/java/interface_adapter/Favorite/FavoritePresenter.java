package interface_adapter.Favorite;

import use_case.Favorite.FavoriteOutputBoundary;
import use_case.Favorite.FavoriteOutputData;

/** Converts use-case results into state that the view can display. */
public class FavoritePresenter implements FavoriteOutputBoundary {
    private final FavoriteViewModel viewModel;

    /**
     * Connects add results to the view model.
     *
     * @param viewModel model that publishes add-to-favorites feedback
     */
    public FavoritePresenter(FavoriteViewModel viewModel) {
        if (viewModel == null) {
            throw new IllegalArgumentException("Favorite view model is required");
        }
        this.viewModel = viewModel;
    }

    /** {@inheritDoc} */
    @Override
    public void prepareSuccessView(FavoriteOutputData outputData) {
        viewModel.setState(new FavoriteState(
                outputData.getUsername(),
                outputData.getTmdbMovieId(),
                outputData.getMessage(),
                true));
    }

    /** {@inheritDoc} */
    @Override
    public void prepareFailView(String message) {
        viewModel.setState(new FavoriteState("", 0, message, false));
    }
}
