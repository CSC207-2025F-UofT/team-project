package interface_adapter.MovieDetail;

import interface_adapter.ViewManagerModel;
import user_case.MovieDetail.MovieDetailOutputBoundary;
import user_case.MovieDetail.MovieDetailOutputData;

public class MovieDetailPresenter implements MovieDetailOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final MovieDetailViewModel movieDetailViewModel;

    public MovieDetailPresenter(ViewManagerModel viewManagerModel,
                                MovieDetailViewModel movieDetailViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.movieDetailViewModel = movieDetailViewModel;
    }

    @Override
    public void prepareSuccessView(MovieDetailOutputData outputData) {
        MovieDetailState state = movieDetailViewModel.getState();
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

        viewManagerModel.setState(MovieDetailViewModel.VIEW_NAME);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        MovieDetailState state = movieDetailViewModel.getState();
        state.setErrorMessage(errorMessage);
        movieDetailViewModel.setState(state);
        movieDetailViewModel.notifyStateChanged();
    }
}