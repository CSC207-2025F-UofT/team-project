package moviedetailinteractortest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import entities.Movie;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.Detail.DetailDataAccessInterface;
import use_case.Detail.DetailInputData;
import use_case.Detail.DetailInteractor;
import use_case.Detail.DetailOutputBoundary;
import use_case.Detail.DetailOutputData;

/**
 * Tests for the Movie Detail use case interactor.
 */
public class MovieDetailInteractorTest {

    /**
     * Sample valid movie ID for testing.
     */
    private static final int VALID_MOVIE_ID = 101;

    /**
     * Sample missing movie ID for testing.
     */
    private static final int MISSING_MOVIE_ID = 999;

    /**
     * Sample movie rating for testing.
     */
    private static final int MOVIE_RATING = 88;

    @Test
    void testSuccess() {
        final Movie movie = new Movie(
                "Inception", VALID_MOVIE_ID, "Dream", "2010-07-16",
                MOVIE_RATING, "/p.jpg");

        final DetailDataAccessInterface dao =
                new DetailDataAccessInterface() {
                    @Override
                    public Movie getMovieById(final int id) {
                        return movie;
                    }

                    @Override
                    public String getNetflixUrl(final int id) {
                        return "https://netflix.com/101";
                    }

                    @Override
                    public List<Movie> getSimilarMovies(final int id) {
                        return Collections.emptyList();
                    }
                };

        final DetailOutputBoundary presenter =
                new DetailOutputBoundary() {
                    @Override
                    public void prepareSuccessView(
                            final DetailOutputData data) {
                        assertEquals(VALID_MOVIE_ID, data.getMovieID());
                        assertEquals("Inception", data.getName());
                    }

                    @Override
                    public void prepareFailView(final String error) {
                        fail("Should not fail");
                    }
                };

        final DetailInteractor interactor =
                new DetailInteractor(dao, presenter);
        interactor.execute(new DetailInputData(VALID_MOVIE_ID));
    }

    @Test
    void testMovieNotFound() {
        final DetailDataAccessInterface dao =
                new DetailDataAccessInterface() {
                    @Override
                    public Movie getMovieById(final int id) {
                        return null;
                    }

                    @Override
                    public String getNetflixUrl(final int id) {
                        return null;
                    }

                    @Override
                    public List<Movie> getSimilarMovies(final int id) {
                        return null;
                    }
                };

        final DetailOutputBoundary presenter =
                new DetailOutputBoundary() {
                    @Override
                    public void prepareSuccessView(
                            final DetailOutputData data) {
                        fail("Should not succeed");
                    }

                    @Override
                    public void prepareFailView(final String error) {
                        assertEquals("Movie not found for ID: 999", error);
                    }
                };

        final DetailInteractor interactor =
                new DetailInteractor(dao, presenter);
        interactor.execute(new DetailInputData(MISSING_MOVIE_ID));
    }
}
