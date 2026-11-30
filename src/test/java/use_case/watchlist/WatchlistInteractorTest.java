package use_case.watchlist;

import entity.Movie;
import entity.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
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
