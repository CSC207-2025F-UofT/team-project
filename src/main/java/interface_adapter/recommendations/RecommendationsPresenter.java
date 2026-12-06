package interface_adapter.recommendations;

import java.util.ArrayList;
import java.util.List;
import use_case.recommendations.RecommendationsOutputBoundary;
import use_case.recommendations.RecommendationsOutputData;
import use_case.recommendations.RecommendedMovie;

/**
 * Updates the recommendations view model. It does not switch screens: the user is already on the
 * Recommendations view when they ask, and this runs on the view's background thread.
 */
public class RecommendationsPresenter implements RecommendationsOutputBoundary {
  private final RecommendationsViewModel recommendationsViewModel;

  /**
   * Creates the presenter.
   *
   * @param recommendationsViewModel the view model to update
   */
  public RecommendationsPresenter(RecommendationsViewModel recommendationsViewModel) {
    this.recommendationsViewModel = recommendationsViewModel;
  }

  @Override
  public void prepareSuccessView(RecommendationsOutputData outputData) {
    final List<String> lines = new ArrayList<>();
    final List<Integer> movieIds = new ArrayList<>();
    for (RecommendedMovie movie : outputData.getRecommendations()) {
      lines.add(format(movie));
      movieIds.add(movie.getMovieId());
    }

    final RecommendationsState state = recommendationsViewModel.getState();
    state.setRecommendations(lines);
    state.setMovieIds(movieIds);
    state.setErrorMessage(null);
    recommendationsViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final RecommendationsState state = recommendationsViewModel.getState();
    state.setRecommendations(new ArrayList<>());
    state.setMovieIds(new ArrayList<>());
    state.setErrorMessage(errorMessage);
    recommendationsViewModel.notifyStateChanged();
  }

  /** Formats one line, e.g. "Tenet (2020) - because you liked Inception". */
  static String format(RecommendedMovie movie) {
    final String year = movie.getReleaseYear() > 0 ? " (" + movie.getReleaseYear() + ")" : "";
    return movie.getTitle() + year + " - because you liked " + movie.getBecauseYouLiked();
  }
}
