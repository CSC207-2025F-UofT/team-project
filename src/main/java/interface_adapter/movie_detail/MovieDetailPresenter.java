package interface_adapter.movie_detail;

import use_case.movie_detail.MovieDetailOutputBoundary;
import use_case.movie_detail.MovieDetailOutputData;

public class MovieDetailPresenter implements MovieDetailOutputBoundary {
    private final MovieDetailViewModel viewModel;

    public MovieDetailPresenter(MovieDetailViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(MovieDetailOutputData outputData) {
        MovieDetailState state = new MovieDetailState();
        state.setTitle(outputData.getTitle());
        state.setYear(outputData.getYear());
        state.setPosterURL(outputData.getPosterURL());
        state.setGenres(outputData.getGenres());
        state.setDirector(outputData.getDirector());
        state.setCast(outputData.getCast());
        state.setWatched(outputData.isWatched());
        state.setRating(outputData.getRating());
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        MovieDetailState state = new MovieDetailState();
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
