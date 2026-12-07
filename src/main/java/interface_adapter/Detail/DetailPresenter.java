package interface_adapter.Detail;

import interface_adapter.ViewManagerModel;
import use_case.Detail.DetailOutputBoundary;
import use_case.Detail.DetailOutputData;

/**
 * The presenter for the Movie Detail Use Case.
 */
public class DetailPresenter implements DetailOutputBoundary {

    /** The view manager model. */
    private final ViewManagerModel viewManagerModel;

    /** The movie detail view model. */
    private final DetailViewModel movieDetailViewModel;

    /**
     * Constructs a DetailPresenter with the given view models.
     *
     * @param managerModel the view manager model
     * @param detailViewModel the movie detail view model
     */
    public DetailPresenter(final ViewManagerModel managerModel,
                           final DetailViewModel detailViewModel) {
        this.viewManagerModel = managerModel;
        this.movieDetailViewModel = detailViewModel;
    }

    /**
     * Prepares the success view with the retrieved movie details.
     *
     * @param outputData the output data containing movie details
     */
    @Override
    public void prepareSuccessView(final DetailOutputData outputData) {
        final DetailState state = movieDetailViewModel.getState();
        state.setMovieID(outputData.getMovieID());
        state.setName(outputData.getName());
        state.setDescription(outputData.getDescription());
        state.setRating(outputData.getRating());
        state.setReleaseDate(outputData.getReleaseDate());
        state.setPosterPath(outputData.getPosterPath());
        state.setNetflixUrl(outputData.getNetflixUrl());
        state.setSimilarMovieNames(outputData.getSimilarMovieNames());
        state.setSimilarMovieDescriptions(
                outputData.getSimilarMovieDescriptions());
        state.setSimilarMovieRatings(outputData.getSimilarMovieRatings());
        state.setSimilarMovieReleaseDates(
                outputData.getSimilarMovieReleaseDates());
        state.setSimilarMoviePosterPaths(
                outputData.getSimilarMoviePosterPaths());
        state.setErrorMessage(null);

        movieDetailViewModel.setState(state);
        movieDetailViewModel.notifyStateChanged();

        viewManagerModel.setState(DetailViewModel.VIEW_NAME);
    }

    /**
     * Prepares the fail view with an error message.
     *
     * @param errorMessage the error message to display
     */
    @Override
    public void prepareFailView(final String errorMessage) {
        final DetailState state = movieDetailViewModel.getState();
        state.setErrorMessage(errorMessage);
        movieDetailViewModel.setState(state);
        movieDetailViewModel.notifyStateChanged();
    }
}
