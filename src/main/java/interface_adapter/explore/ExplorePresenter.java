package interface_adapter.explore;

import java.util.ArrayList;
import java.util.List;
import use_case.explore.ExploreOutputBoundary;
import use_case.explore.ExploreOutputData;

/** Converts explore use-case output into view-model state. */
public class ExplorePresenter implements ExploreOutputBoundary {
  private final ExploreViewModel exploreViewModel;

  /**
   * Creates a presenter for the explore screen.
   *
   * @param exploreViewModel model containing search results and status
   * @throws IllegalArgumentException if the view model is {@code null}
   */
  public ExplorePresenter(ExploreViewModel exploreViewModel) {
    if (exploreViewModel == null) {
      throw new IllegalArgumentException("Explore view model must not be null.");
    }
    this.exploreViewModel = exploreViewModel;
  }

  /**
   * Converts successful search output into view-model state.
   *
   * @param outputData query and matching movie details
   * @throws IllegalArgumentException if output data is {@code null}
   */
  @Override
  public void prepareSuccessView(ExploreOutputData outputData) {
    if (outputData == null) {
      throw new IllegalArgumentException("Explore output data must not be null.");
    }
    final ExploreState state = new ExploreState();
    state.setQuery(outputData.getQuery());
    final List<ExploreState.MovieResult> movies = new ArrayList<>();
    for (ExploreOutputData.MovieData movie : outputData.getMovies()) {
      movies.add(
          new ExploreState.MovieResult(
              movie.getMovieID(),
              movie.getTitle(),
              movie.getReleaseYear(),
              movie.getGenres(),
              movie.getDirector(),
              movie.getOverview(),
              movie.getPosterURL()));
    }
    state.setMovies(movies);
    exploreViewModel.setState(state);
    notifyViewModel();
  }

  /**
   * Prepares view-model state containing a search error.
   *
   * @param errorMessage error message to show
   * @param query query that produced the error
   */
  @Override
  public void prepareFailView(String errorMessage, String query) {
    final ExploreState state = new ExploreState();
    state.setQuery(query);
    state.setErrorMessage(errorMessage);
    exploreViewModel.setState(state);
    notifyViewModel();
  }

  /** Notifies the view model that search results have changed. */
  private void notifyViewModel() {
    exploreViewModel.notifyStateChanged();
  }
}
