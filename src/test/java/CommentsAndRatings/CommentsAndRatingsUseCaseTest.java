package CommentsAndRatingsUseCaseTest;

import entities.FilmFeedback;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsPresenter;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsViewModel;
import org.junit.jupiter.api.Test;
import use_case.CommentsAndRatings.CommentsAndRatingsDataAccessInterface;
import use_case.CommentsAndRatings.CommentsAndRatingsInputData;
import use_case.CommentsAndRatings.CommentsAndRatingsInteractor;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the CommentsAndRatings Use Case without contacting TMDB
 */
class CommentsAndRatingsUseCaseTest {

    @Test
    void success() {
        // Simulate TMDB returning one review
        CommentsAndRatingsDataAccessInterface fakeDao = movieId ->
                List.of(new FilmFeedback("Alice", "Great movie", 9.0));

        CommentsAndRatingsViewModel viewModel = new CommentsAndRatingsViewModel();
        CommentsAndRatingsInteractor interactor = new CommentsAndRatingsInteractor(
                fakeDao, new CommentsAndRatingsPresenter(viewModel));

        interactor.execute(new CommentsAndRatingsInputData(550));

        assertEquals(List.of("Alice (9.0)\nGreat movie"),
                viewModel.getState().getCommentsAndRatings());
    }

    @Test
    void noCommentsAndRatings() {
        CommentsAndRatingsDataAccessInterface fakeDao = movieId -> List.of();
        CommentsAndRatingsViewModel viewModel = new CommentsAndRatingsViewModel();
        CommentsAndRatingsInteractor interactor = new CommentsAndRatingsInteractor(
                fakeDao, new CommentsAndRatingsPresenter(viewModel));

        interactor.execute(new CommentsAndRatingsInputData(550));

        assertTrue(viewModel.getState().getCommentsAndRatings().isEmpty());
    }

    @Test
    void apiError() {
        CommentsAndRatingsDataAccessInterface fakeDao = movieId -> {
            throw new IOException("TMDB error");
        };
        CommentsAndRatingsViewModel viewModel = new CommentsAndRatingsViewModel();
        CommentsAndRatingsInteractor interactor = new CommentsAndRatingsInteractor(
                fakeDao, new CommentsAndRatingsPresenter(viewModel));

        interactor.execute(new CommentsAndRatingsInputData(550));

        assertEquals("Failed to retrieve reviews",
                viewModel.getState().getErrorMessage());
    }
}

