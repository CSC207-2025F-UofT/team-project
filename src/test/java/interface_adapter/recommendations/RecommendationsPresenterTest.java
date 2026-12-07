package interface_adapter.recommendations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.recommendations.RecommendationsOutputData;
import use_case.recommendations.RecommendedMovie;

class RecommendationsPresenterTest {

  @Test
  void successShowsLinesAndMovieIds() {
    final RecommendationsViewModel viewModel = new RecommendationsViewModel();
    final int[] notified = {0};
    viewModel.addListener(() -> notified[0]++);
    viewModel.getState().setErrorMessage("old error");

    new RecommendationsPresenter(viewModel)
        .prepareSuccessView(
            new RecommendationsOutputData(
                List.of(
                    new RecommendedMovie(27205, "Inception", 2010, "", "Interstellar"),
                    new RecommendedMovie(1, "No Year", 0, "", "Interstellar"))));

    final RecommendationsState state = viewModel.getState();
    assertEquals(
        List.of(
            "Inception (2010) - because you liked Interstellar",
            "No Year - because you liked Interstellar"),
        state.getRecommendations());
    assertEquals(List.of(27205, 1), state.getMovieIds());
    assertNull(state.getErrorMessage());
    assertEquals(1, notified[0]);
  }

  @Test
  void failClearsResultsAndShowsMessage() {
    final RecommendationsViewModel viewModel = new RecommendationsViewModel();
    viewModel.getState().setRecommendations(List.of("old line"));
    viewModel.getState().setMovieIds(List.of(5));

    new RecommendationsPresenter(viewModel).prepareFailView("No luck");

    final RecommendationsState state = viewModel.getState();
    assertTrue(state.getRecommendations().isEmpty());
    assertTrue(state.getMovieIds().isEmpty());
    assertEquals("No luck", state.getErrorMessage());
  }
}
