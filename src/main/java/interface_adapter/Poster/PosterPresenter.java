package interface_adapter.Poster;

import use_case.Poster.PosterOutputBoundary;
import use_case.Poster.PosterOutputData;

/**
 * Presenter for the View Movie Poster Use Case.
 */
public final class PosterPresenter implements PosterOutputBoundary {

  /** The view model updated by this presenter. */
  private final PosterViewModel viewModel;

  /**
   * Constructs a PosterPresenter with the given view model.
   *
   * @param posterViewModel the view model for displaying movie posters
   */
  public PosterPresenter(final PosterViewModel posterViewModel) {
    this.viewModel = posterViewModel;
  }

  @Override
  public void preparePosterView(final PosterOutputData outputData) {
    PosterState state = viewModel.getState();
    state.setMovieTitle(outputData.getMovieTitle());
    state.setPosterImage(outputData.getPosterImage());
    state.setPlaceholder(outputData.isPlaceholder());
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
