package interface_adapter.Detail;

import interface_adapter.ViewManagerModel;
import use_case.Detail.DetailOutputBoundary;
import use_case.Detail.DetailOutputData;

public class DetailPresenter implements DetailOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final DetailViewModel movieDetailViewModel;

    public DetailPresenter(ViewManagerModel viewManagerModel,
                           DetailViewModel movieDetailViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.movieDetailViewModel = movieDetailViewModel;
    }

    @Override
    public void prepareSuccessView(DetailOutputData outputData) {
        DetailState state = movieDetailViewModel.getState();
        state.setMovieID(outputData.getMovieID());
        state.setName(outputData.getName());
        state.setDescription(outputData.getDescription());
        state.setRating(outputData.getRating());
        state.setReleaseDate(outputData.getReleaseDate());
        state.setPosterPath(outputData.getPosterPath());
        state.setNetflixUrl(outputData.getNetflixUrl());
        state.setSimilarMovieNames(outputData.getSimilarMovieNames());
        state.setSimilarMovieDescriptions(outputData.getSimilarMovieDescriptions());
        state.setSimilarMovieRatings(outputData.getSimilarMovieRatings());
        state.setSimilarMovieReleaseDates(outputData.getSimilarMovieReleaseDates());
        state.setSimilarMoviePosterPaths(outputData.getSimilarMoviePosterPaths());
        state.setErrorMessage(null);

        movieDetailViewModel.setState(state);
        movieDetailViewModel.notifyStateChanged();

        viewManagerModel.setState(DetailViewModel.VIEW_NAME);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        DetailState state = movieDetailViewModel.getState();
        state.setErrorMessage(errorMessage);
        movieDetailViewModel.setState(state);
        movieDetailViewModel.notifyStateChanged();
    }
}