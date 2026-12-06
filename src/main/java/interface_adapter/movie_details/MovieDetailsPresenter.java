package interface_adapter.movie_details;

import use_case.movie_details.MovieDetailsOutputBoundary;
import use_case.movie_details.MovieDetailsOutputData;

public class MovieDetailsPresenter implements MovieDetailsOutputBoundary {
    private final MovieDetailsViewModel viewModel;

    public MovieDetailsPresenter(MovieDetailsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(MovieDetailsOutputData outputData) {
        MovieDetailsState state = new MovieDetailsState();
        state.setMovieId(outputData.getMovieId());
        state.setTitle(outputData.getTitle());
        state.setPosterURL(outputData.getPosterURL());
        state.setYear(outputData.getYear());
        state.setGenres(outputData.getGenres());
        state.setDirector(outputData.getDirector());
        state.setCast(outputData.getCast());
        state.setOverview(outputData.getOverview());
        state.setRuntimeMinutes(outputData.getRuntimeMinutes());
        state.setInWatchlist(outputData.isInWatchlist());
        state.setWatched(outputData.isWatched());
        state.setRating(outputData.getRating());
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        MovieDetailsState state = new MovieDetailsState();
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
