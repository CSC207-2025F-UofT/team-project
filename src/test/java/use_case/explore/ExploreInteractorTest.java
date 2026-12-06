package use_case.explore;

import entity.Movie;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExploreInteractorTest {

    private static class FakeMovieDataAccess implements ExploreDataAccessInterface {
        private List<Movie> movies = List.of();
        private String searchedQuery;
        private IOException ioException;
        private InterruptedException interruptedException;
        private int searchCount;

        @Override
        public List<Movie> searchMovies(String query) throws IOException, InterruptedException {
            searchCount++;
            searchedQuery = query;
            if (ioException != null) {
                throw ioException;
            }
            if (interruptedException != null) {
                throw interruptedException;
            }
            return movies;
        }
    }

    private static class RecordingPresenter implements ExploreOutputBoundary {
        private ExploreOutputData success;
        private String error;
        private String errorQuery;

        @Override
        public void prepareSuccessView(ExploreOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage, String query) {
            error = errorMessage;
            errorQuery = query;
        }
    }

    @Test
    void searchesWithTrimmedQueryAndMapsMovieFieldsToOutputData() {
        final Movie movie = new Movie(
                42,
                "Arrival",
                2016,
                Set.of("Drama", "Science Fiction"),
                "Denis Villeneuve",
                "A linguist works to communicate with visitors.",
                "https://example.com/arrival.jpg");
        final FakeMovieDataAccess dataAccess = new FakeMovieDataAccess();
        dataAccess.movies = List.of(movie);
        final RecordingPresenter presenter = new RecordingPresenter();

        new ExploreInteractor(dataAccess, presenter).execute(new ExploreInputData("  Arrival  "));

        assertEquals(1, dataAccess.searchCount);
        assertEquals("Arrival", dataAccess.searchedQuery);
        assertNull(presenter.error);
        assertEquals("Arrival", presenter.success.getQuery());
        assertEquals(1, presenter.success.getMovies().size());

        final ExploreOutputData.MovieData result = presenter.success.getMovies().get(0);
        assertEquals(42, result.getMovieID());
        assertEquals("Arrival", result.getTitle());
        assertEquals(2016, result.getReleaseYear());
        assertEquals(Set.of("Drama", "Science Fiction"), result.getGenres());
        assertEquals("Denis Villeneuve", result.getDirector());
        assertEquals("A linguist works to communicate with visitors.", result.getOverview());
        assertEquals("https://example.com/arrival.jpg", result.getPosterURL());
    }

    @Test
    void emptySearchResultIsReportedAsSuccessful() {
        final FakeMovieDataAccess dataAccess = new FakeMovieDataAccess();
        final RecordingPresenter presenter = new RecordingPresenter();

        new ExploreInteractor(dataAccess, presenter).execute(new ExploreInputData("Arrival"));

        assertNull(presenter.error);
        assertEquals("Arrival", presenter.success.getQuery());
        assertTrue(presenter.success.getMovies().isEmpty());
    }

    @Test
    void nullSearchResultIsReportedAsSuccessfulEmptyResult() {
        final FakeMovieDataAccess dataAccess = new FakeMovieDataAccess();
        dataAccess.movies = null;
        final RecordingPresenter presenter = new RecordingPresenter();

        new ExploreInteractor(dataAccess, presenter).execute(new ExploreInputData("Arrival"));

        assertNull(presenter.error);
        assertTrue(presenter.success.getMovies().isEmpty());
    }

    @Test
    void nullAndBlankInputsFailWithoutSearching() {
        final FakeMovieDataAccess dataAccess = new FakeMovieDataAccess();
        final RecordingPresenter presenter = new RecordingPresenter();
        final ExploreInteractor interactor = new ExploreInteractor(dataAccess, presenter);

        interactor.execute(null);

        assertEquals(ExploreInteractor.BLANK_QUERY_MESSAGE, presenter.error);
        assertNull(presenter.success);
        assertEquals(0, dataAccess.searchCount);
        assertEquals("", presenter.errorQuery);

        presenter.error = null;
        interactor.execute(new ExploreInputData(null));

        assertEquals(ExploreInteractor.BLANK_QUERY_MESSAGE, presenter.error);
        assertNull(presenter.success);
        assertEquals(0, dataAccess.searchCount);

        presenter.error = null;
        interactor.execute(new ExploreInputData(" \t "));

        assertEquals(ExploreInteractor.BLANK_QUERY_MESSAGE, presenter.error);
        assertNull(presenter.success);
        assertEquals(0, dataAccess.searchCount);
    }

    @Test
    void ioFailureIsReportedToPresenter() {
        final FakeMovieDataAccess dataAccess = new FakeMovieDataAccess();
        dataAccess.ioException = new IOException("TMDB unavailable");
        final RecordingPresenter presenter = new RecordingPresenter();

        new ExploreInteractor(dataAccess, presenter).execute(new ExploreInputData("Arrival"));

        assertEquals(1, dataAccess.searchCount);
        assertEquals(ExploreInteractor.SEARCH_FAILED_MESSAGE + "TMDB unavailable", presenter.error);
        assertNull(presenter.success);
        assertEquals("Arrival", presenter.errorQuery);
    }

    @Test
    void ioFailureWithoutMessageUsesFallback() {
        final FakeMovieDataAccess dataAccess = new FakeMovieDataAccess();
        dataAccess.ioException = new IOException();
        final RecordingPresenter presenter = new RecordingPresenter();

        new ExploreInteractor(dataAccess, presenter).execute(new ExploreInputData("Arrival"));

        assertEquals(ExploreInteractor.SEARCH_FAILED_MESSAGE + "request failed", presenter.error);
        assertEquals("Arrival", presenter.errorQuery);
        assertNull(presenter.success);
    }

    @Test
    void interruptionIsReportedAndInterruptFlagIsRestored() {
        Thread.interrupted();
        final InterruptedException interruption = new InterruptedException("cancelled");
        final FakeMovieDataAccess dataAccess = new FakeMovieDataAccess();
        dataAccess.interruptedException = interruption;
        final RecordingPresenter presenter = new RecordingPresenter();

        try {
            new ExploreInteractor(dataAccess, presenter).execute(new ExploreInputData("Arrival"));

            assertEquals(ExploreInteractor.SEARCH_FAILED_MESSAGE + "request was interrupted",
                    presenter.error);
            assertNull(presenter.success);
            assertTrue(Thread.currentThread().isInterrupted());
        }
        finally {
            Thread.interrupted();
        }
    }

    @Test
    void constructorRejectsNullDependencies() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeMovieDataAccess dataAccess = new FakeMovieDataAccess();

        assertThrows(IllegalArgumentException.class, () -> new ExploreInteractor(null, presenter));
        assertThrows(IllegalArgumentException.class, () -> new ExploreInteractor(dataAccess, null));
    }
}
