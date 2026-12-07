package interface_adapter.Favorite;

import use_case.Favorite.FavoriteOutputBoundary;
import use_case.Favorite.FavoriteOutputData;

/** Converts use-case results into state that the view can display. */
public class FavoritePresenter implements FavoriteOutputBoundary {
    /** Receives feedback for the most recent add request. */
    private final FavoriteViewModel feedbackModel;

    /**
     * Connects add results to the view model.
     *
     * @param viewModel model that publishes add-to-favorites feedback
     */
    public FavoritePresenter(final FavoriteViewModel viewModel) {
        if (viewModel == null) {
            throw new IllegalArgumentException(
                    "Favorite view model is required");
        }
        feedbackModel = viewModel;
    }

    /** {@inheritDoc} */
    @Override
    public void prepareSuccessView(final FavoriteOutputData outputData) {
        feedbackModel.setState(new FavoriteState(
                outputData.getUsername(),
                outputData.getTmdbMovieId(),
                outputData.getMessage(),
                true));
    }

    /** {@inheritDoc} */
    @Override
    public void prepareFailView(final String message) {
        feedbackModel.setState(new FavoriteState("", 0, message, false));
    }
}
