package use_case.watchlist;

import entity.Movie;
import entity.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WatchlistInteractorTest {

    private InMemoryWatchlistDAO dao;
    private TestPresenter presenter;
    private WatchlistInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryWatchlistDAO();
        presenter = new TestPresenter();
        interactor = new WatchlistInteractor(dao, presenter);
    }

    private static Review createSampleReview(int id, String title, double rating) {
        return new Review(
                new Movie(id, title, 2020, Set.of("Drama"), "Director", "Overview", "url", 120),
                rating,
                "Great film",
                LocalDate.of(2026, 1, 15)
        );
    }

    @Test
    void loadWatchlistSuccess() {
        dao.saveReview(createSampleReview(1, "Movie 1", 4.0));
        dao.saveReview(createSampleReview(2, "Movie 2", 5.0));

        interactor.loadWatchlist();

        assertTrue(presenter.isSuccessCalled());
        assertNotNull(presenter.getOutputData());
        assertEquals(2, presenter.getOutputData().getEntries().size());
        assertEquals("Movie 1", presenter.getOutputData().getEntries().get(0).getTitle());
        assertEquals("", presenter.getOutputData().getMessage());
    }

    @Test
    void addToWatchlistSuccess() {
        final AddToWatchlistInputData inputData = new AddToWatchlistInputData(
                27205,
                "Inception",
                2010,
                List.of("Sci-Fi", "Action"),
                "Christopher Nolan",
                "A thief who steals corporate secrets.",
                "https://image.tmdb.org/t/p/w500/poster.jpg",
                148,
                4.5,
                "Mind-bending thriller.",
                "2026-10-03"
        );

        interactor.addToWatchlist(inputData);

        assertTrue(presenter.isSuccessCalled());
        assertEquals("Movie added to watchlist.", presenter.getOutputData().getMessage());
        assertEquals(1, presenter.getOutputData().getEntries().size());

        final Review saved = dao.getReview(27205);
        assertNotNull(saved);
        assertEquals("Inception", saved.getMovie().getTitle());
        assertEquals(2010, saved.getMovie().getReleaseYear());
        assertEquals(Set.of("Sci-Fi", "Action"), saved.getMovie().getGenres());
        assertEquals("Christopher Nolan", saved.getMovie().getDirector());
        assertEquals("A thief who steals corporate secrets.", saved.getMovie().getOverview());
        assertEquals("https://image.tmdb.org/t/p/w500/poster.jpg", saved.getMovie().getPosterURL());
        assertEquals(148, saved.getMovie().getRuntimeMinutes());
        assertEquals(4.5, saved.getRating());
        assertEquals("Mind-bending thriller.", saved.getReview());
        assertEquals(LocalDate.of(2026, 10, 3), saved.getDateWatched());
    }

    @Test
    void addToWatchlistDuplicateMovieFails() {
        dao.saveReview(createSampleReview(10, "Existing Movie", 4.5));

        interactor.addToWatchlist(new AddToWatchlistInputData(
                10, "Existing Movie", 2020, List.of("Drama"), "Director", "Overview", "url",
                120, 3.0, "Duplicate", "2026-05-01"));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Movie is already in watchlist.", presenter.getErrorMessage());
        assertEquals(4.5, dao.getReview(10).getRating());
    }

    @Test
    void addToWatchlistNullInputFails() {
        interactor.addToWatchlist(null);

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Invalid movie.", presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistInvalidMovieIdFails() {
        interactor.addToWatchlist(new AddToWatchlistInputData(
                0, "Movie", 2020, List.of(), "Director", "Overview", "", 100,
                4.0, "Good", "2026-05-01"));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Invalid movie.", presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistBlankTitleFails() {
        interactor.addToWatchlist(new AddToWatchlistInputData(
                42, "   ", 2020, List.of(), "Director", "Overview", "", 100,
                4.0, "Good", "2026-05-01"));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Movie title is required.", presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistInvalidRatingNegativeFails() {
        interactor.addToWatchlist(new AddToWatchlistInputData(
                42, "Movie", 2020, List.of(), "Director", "Overview", "", 100,
                -0.5, "Bad rating", "2026-05-01"));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Rating must be between 0.0 and 5.0.", presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistInvalidRatingTooHighFails() {
        interactor.addToWatchlist(new AddToWatchlistInputData(
                42, "Movie", 2020, List.of(), "Director", "Overview", "", 100,
                5.5, "Too high", "2026-05-01"));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Rating must be between 0.0 and 5.0.", presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistNanRatingFails() {
        interactor.addToWatchlist(new AddToWatchlistInputData(
                42, "Movie", 2020, List.of(), "Director", "Overview", "", 100,
                Double.NaN, "NaN rating", "2026-05-01"));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Rating must be between 0.0 and 5.0.", presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistBlankDateWatchedFails() {
        interactor.addToWatchlist(new AddToWatchlistInputData(
                42, "Movie", 2020, List.of(), "Director", "Overview", "", 100,
                4.0, "No date", "   "));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Date watched is required (YYYY-MM-DD).", presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistInvalidDateFormatFails() {
        interactor.addToWatchlist(new AddToWatchlistInputData(
                42, "Movie", 2020, List.of(), "Director", "Overview", "", 100,
                4.0, "Bad date", "10/03/2026"));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Invalid date format. Use YYYY-MM-DD.", presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistDateBeforeReleaseYearFails() {
        interactor.addToWatchlist(new AddToWatchlistInputData(
                42, "Movie", 2020, List.of(), "Director", "Overview", "", 100,
                4.0, "Time travel", "2019-12-31"));

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Date watched cannot be before the release year (2020).",
                presenter.getErrorMessage());
        assertTrue(dao.getAllReviews().isEmpty());
    }

    @Test
    void addToWatchlistNormalizesNullFieldsAndNegativeRuntime() {
        final AddToWatchlistInputData inputData = new AddToWatchlistInputData(
                99, "  Test Film  ", 2024, Arrays.asList("Drama", null, "  "),
                null, null, null, -5, 3.5, null, " 2026-06-15 ");
        interactor.addToWatchlist(inputData);

        assertTrue(presenter.isSuccessCalled());
        final Review saved = dao.getReview(99);
        assertNotNull(saved);
        assertEquals("Test Film", saved.getMovie().getTitle());
        assertEquals(Set.of("Drama"), saved.getMovie().getGenres());
        assertEquals("", saved.getMovie().getDirector());
        assertEquals("", saved.getMovie().getOverview());
        assertEquals("", saved.getMovie().getPosterURL());
        assertEquals(0, saved.getMovie().getRuntimeMinutes());
        assertEquals(3.5, saved.getRating());
        assertEquals("", saved.getReview());
        assertEquals(LocalDate.of(2026, 6, 15), saved.getDateWatched());
    }

    @Test
    void updateReviewSuccess() {
        dao.saveReview(createSampleReview(10, "Original Movie", 3.0));

        interactor.updateReview(10, 4.5, "Updated review text", "2026-05-20");

        assertTrue(presenter.isSuccessCalled());
        assertEquals("Entry updated successfully.", presenter.getOutputData().getMessage());

        Review updated = dao.getReview(10);
        assertNotNull(updated);
        assertEquals(4.5, updated.getRating());
        assertEquals("Updated review text", updated.getReview());
        assertEquals(LocalDate.of(2026, 5, 20), updated.getDateWatched());
    }

    @Test
    void updateReviewMovieNotFound() {
        interactor.updateReview(999, 4.0, "Review", "2026-01-01");

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Movie not found in watchlist.", presenter.getErrorMessage());
    }

    @Test
    void updateReviewInvalidRatingNegative() {
        dao.saveReview(createSampleReview(1, "Movie", 3.0));

        interactor.updateReview(1, -0.5, "Review", "2026-01-01");

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Rating must be between 0.0 and 5.0.", presenter.getErrorMessage());
    }

    @Test
    void updateReviewInvalidRatingTooHigh() {
        dao.saveReview(createSampleReview(1, "Movie", 3.0));

        interactor.updateReview(1, 5.5, "Review", "2026-01-01");

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Rating must be between 0.0 and 5.0.", presenter.getErrorMessage());
    }

    @Test
    void updateReviewInvalidDateFormat() {
        dao.saveReview(createSampleReview(1, "Movie", 3.0));

        interactor.updateReview(1, 4.0, "Review", "not-a-date");

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Invalid date format. Use YYYY-MM-DD.", presenter.getErrorMessage());
    }

    @Test
    void updateReviewDateBeforeReleaseYearFails() {
        dao.saveReview(createSampleReview(1, "Movie", 3.0));

        interactor.updateReview(1, 4.0, "Review", "2019-06-01");

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Date watched cannot be before the release year (2020).",
                presenter.getErrorMessage());
        assertEquals(LocalDate.of(2026, 1, 15), dao.getReview(1).getDateWatched());
    }

    @Test
    void updateReviewWithEmptyDateClearsDate() {
        dao.saveReview(createSampleReview(1, "Movie", 3.0));

        interactor.updateReview(1, 4.0, "Review", "");

        assertTrue(presenter.isSuccessCalled());
        assertNull(dao.getReview(1).getDateWatched());
    }

    @Test
    void deleteReviewSuccess() {
        dao.saveReview(createSampleReview(1, "Movie 1", 4.0));
        dao.saveReview(createSampleReview(2, "Movie 2", 5.0));

        interactor.deleteReview(1);

        assertTrue(presenter.isSuccessCalled());
        assertEquals("Entry removed from watchlist.", presenter.getOutputData().getMessage());
        assertEquals(1, presenter.getOutputData().getEntries().size());
        assertFalse(dao.existsById(1));
        assertTrue(dao.existsById(2));
    }

    @Test
    void deleteReviewNotFound() {
        interactor.deleteReview(999);

        assertFalse(presenter.isSuccessCalled());
        assertEquals("Movie not found in watchlist.", presenter.getErrorMessage());
    }

    private static class InMemoryWatchlistDAO implements WatchlistDataAccessInterface {
        private final Map<Integer, Review> storage = new HashMap<>();

        @Override
        public void saveReview(Review review) {
            storage.put(review.getMovie().getMovieID(), review);
        }

        @Override
        public void removeReview(int movieID) {
            storage.remove(movieID);
        }

        @Override
        public Review getReview(int movieID) {
            return storage.get(movieID);
        }

        @Override
        public List<Review> getAllReviews() {
            return new ArrayList<>(storage.values());
        }

        @Override
        public boolean existsById(int movieID) {
            return storage.containsKey(movieID);
        }
    }

    private static class TestPresenter implements WatchlistOutputBoundary {
        private WatchlistOutputData outputData;
        private String errorMessage;
        private boolean successCalled = false;

        @Override
        public void prepareSuccessView(WatchlistOutputData outputData) {
            this.outputData = outputData;
            this.successCalled = true;
        }

        @Override
        public void prepareFailView(String error) {
            this.errorMessage = error;
            this.successCalled = false;
        }

        public WatchlistOutputData getOutputData() {
            return outputData;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public boolean isSuccessCalled() {
            return successCalled;
        }
    }
}
