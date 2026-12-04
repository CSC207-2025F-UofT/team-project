package interface_adapter.Poster;

import use_case.Poster.PosterOutputBoundary;
import use_case.Poster.PosterOutputData;

/**
 * Presenter for the View Movie Poster Use Case.
 */
public class PosterPresenter implements PosterOutputBoundary {
    private final PosterViewModel viewModel;

    public PosterPresenter(PosterViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void preparePosterView(PosterOutputData outputData) {
        PosterState state = viewModel.getState();
        state.setMovieTitle(outputData.getMovieTitle());
        state.setPosterImage(outputData.getPosterImage());
        state.setPlaceholder(outputData.isPlaceholder());
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }
}