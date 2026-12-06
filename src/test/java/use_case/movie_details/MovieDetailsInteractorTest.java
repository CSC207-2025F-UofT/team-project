package use_case.movie_details;

import entity.Movie;
import entity.Review;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MovieDetailsInteractorTest {
    private final Movie movie = new Movie(42, "Arrival", 2016, Set.of("Drama"),
            "Denis Villeneuve", "First contact", "https://example.com/arrival.jpg", 116,
            List.of("Amy Adams"));
    private final StubDataAccess dataAccess = new StubDataAccess();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final MovieDetailsInteractor interactor = new MovieDetailsInteractor(dataAccess, presenter);

    @Test
    void returnsMovieDetailsAndSavedReview() {
        dataAccess.review = new Review(movie, 4.5, "Great film", LocalDate.of(2025, 3, 1));

        interactor.execute(new MovieDetailsInputData(42));

        MovieDetailsOutputData details = presenter.details;
        assertNull(presenter.error);
        assertEquals(42, details.getMovieId());
        assertEquals("Arrival", details.getTitle());
        assertEquals("https://example.com/arrival.jpg", details.getPosterURL());
        assertEquals(2016, details.getYear());
        assertEquals(List.of("Drama"), details.getGenres());
        assertEquals("Denis Villeneuve", details.getDirector());
        assertEquals(List.of("Amy Adams"), details.getCast());
        assertEquals("First contact", details.getOverview());
        assertEquals(116, details.getRuntimeMinutes());
        assertTrue(details.isInWatchlist());
        assertTrue(details.isWatched());
        assertEquals(4.5, details.getRating());
    }

    @Test
    void movieWithoutReviewIsUnwatchedAndUnrated() {
        interactor.execute(new MovieDetailsInputData(42));

        assertFalse(presenter.details.isInWatchlist());
        assertFalse(presenter.details.isWatched());
        assertNull(presenter.details.getRating());
    }

    @Test
    void reviewWithoutWatchDateKeepsRating() {
        dataAccess.review = new Review(movie, 3.5, "");

        interactor.execute(new MovieDetailsInputData(42));

        assertTrue(presenter.details.isInWatchlist());
        assertFalse(presenter.details.isWatched());
        assertEquals(3.5, presenter.details.getRating());
    }

    @Test
    void missingSelectionPromptsUserToSelectMovie() {
        interactor.execute(null);

        assertEquals("Select a movie to view its details.", presenter.error);
        assertNull(presenter.details);
    }

    @Test
    void zeroMovieIdIsRejected() {
        interactor.execute(new MovieDetailsInputData(0));

        assertEquals("Select a movie to view its details.", presenter.error);
        assertNull(presenter.details);
    }

    @Test
    void reportsMovieNotFoundForUnknownId() {
        interactor.execute(new MovieDetailsInputData(99));

        assertEquals("Movie not found.", presenter.error);
        assertNull(presenter.details);
    }

    @Test
    void reportsLoadFailureWhenDataSourceIsUnavailable() {
        dataAccess.unavailable = true;

        interactor.execute(new MovieDetailsInputData(42));

        assertEquals("Movie details could not be loaded. Please try again.", presenter.error);
        assertNull(presenter.details);
    }

    private class StubDataAccess implements MovieDetailsDataAccessInterface {
        private Review review;
        private boolean unavailable;

        @Override
        public Movie getMovieDetails(int movieId) throws IOException {
            if (unavailable) {
                throw new IOException("Service unavailable");
            }
            return movieId == movie.getMovieID() ? movie : null;
        }

        @Override
        public Review getReview(int movieId) {
            return movieId == movie.getMovieID() ? review : null;
        }
    }

    private static class RecordingPresenter implements MovieDetailsOutputBoundary {
        private MovieDetailsOutputData details;
        private String error;

        @Override
        public void prepareSuccessView(MovieDetailsOutputData outputData) {
            details = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
