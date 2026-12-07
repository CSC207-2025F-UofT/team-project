package CommentsAndRatings;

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
 * Tests the CommentsAndRatings Use Case without contacting TMDB.
 */
class CommentsAndRatingsUseCaseTest {

    /** The movie ID used for testing. */
    private static final int MOVIE_ID = 550;

    /** The rating for Alice's review. */
    private static final double ALICE_RATING = 9.0;

    /** The rating for Bob's review. */
    private static final double BOB_RATING = 7.0;

    /**
     * Tests successful retrieval of a review.
     */
    @Test
    void success() {
        // Simulate TMDB returning one review.
        CommentsAndRatingsDataAccessInterface fakeDao = movieId ->
                List.of(new FilmFeedback(
                        "Alice", "Great movie", ALICE_RATING));

        CommentsAndRatingsViewModel viewModel =
                new CommentsAndRatingsViewModel();
        CommentsAndRatingsInteractor interactor =
                new CommentsAndRatingsInteractor(
                        fakeDao, new CommentsAndRatingsPresenter(viewModel));

        interactor.execute(new CommentsAndRatingsInputData(MOVIE_ID));

        assertEquals(List.of("Alice (9.0)\nGreat movie"),
                viewModel.getState().getCommentsAndRatings());
    }

    /**
     * Tests retrieval when no reviews are available.
     */
    @Test
    void noCommentsAndRatings() {
        CommentsAndRatingsDataAccessInterface fakeDao =
                movieId -> List.of();

        CommentsAndRatingsViewModel viewModel =
                new CommentsAndRatingsViewModel();

        viewModel.getState().setCommentsAndRatings(List.of("Old review"));

        CommentsAndRatingsInteractor interactor =
                new CommentsAndRatingsInteractor(
                        fakeDao, new CommentsAndRatingsPresenter(viewModel));

        interactor.execute(new CommentsAndRatingsInputData(MOVIE_ID));

        assertTrue(viewModel.getState().getCommentsAndRatings().isEmpty());
        assertEquals("", viewModel.getState().getErrorMessage());
    }

    /**
     * Tests error handling when the API request fails.
     */
    @Test
    void apiError() {
        CommentsAndRatingsDataAccessInterface fakeDao = movieId -> {
            throw new IOException("TMDB error");
        };

        CommentsAndRatingsViewModel viewModel =
                new CommentsAndRatingsViewModel();

        CommentsAndRatingsInteractor interactor =
                new CommentsAndRatingsInteractor(
                        fakeDao, new CommentsAndRatingsPresenter(viewModel));

        interactor.execute(new CommentsAndRatingsInputData(MOVIE_ID));

        assertEquals("Failed to retrieve reviews",
                viewModel.getState().getErrorMessage());
    }

    /**
     * Tests retrieval of a review without a rating.
     */
    @Test
    void noRating() {
        CommentsAndRatingsDataAccessInterface fakeDao = movieId ->
                List.of(new FilmFeedback("Alice", "Great movie", null));

        CommentsAndRatingsViewModel viewModel =
                new CommentsAndRatingsViewModel();

        CommentsAndRatingsInteractor interactor =
                new CommentsAndRatingsInteractor(
                        fakeDao, new CommentsAndRatingsPresenter(viewModel));

        interactor.execute(new CommentsAndRatingsInputData(MOVIE_ID));

        assertEquals(List.of("Alice (No rating)\nGreat movie"),
                viewModel.getState().getCommentsAndRatings());
    }

    /**
     * Tests successful retrieval of multiple reviews.
     */
    @Test
    void multipleReviews() {
        CommentsAndRatingsDataAccessInterface fakeDao = movieId ->
                List.of(new FilmFeedback(
                                "Alice", "Great movie", ALICE_RATING),
                        new FilmFeedback("Bob", "Not bad", BOB_RATING));

        CommentsAndRatingsViewModel viewModel =
                new CommentsAndRatingsViewModel();

        CommentsAndRatingsInteractor interactor =
                new CommentsAndRatingsInteractor(
                        fakeDao, new CommentsAndRatingsPresenter(viewModel));

        interactor.execute(new CommentsAndRatingsInputData(MOVIE_ID));

        assertEquals(List.of("Alice (9.0)\nGreat movie",
                        "Bob (7.0)\nNot bad"),
                viewModel.getState().getCommentsAndRatings());
    }
}
