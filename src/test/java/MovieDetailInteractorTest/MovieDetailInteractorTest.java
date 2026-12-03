package MovieDetailInteractorTest;

import entities.Movie;
import org.junit.jupiter.api.Test;
import use_case.MovieDetail.MovieDetailDataAccessInterface;
import use_case.MovieDetail.MovieDetailInputData;
import use_case.MovieDetail.MovieDetailInteractor;
import use_case.MovieDetail.MovieDetailOutputBoundary;
import use_case.MovieDetail.MovieDetailOutputData;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class MovieDetailInteractorTest {

    @Test
    void testSuccess() {
        Movie movie = new Movie(
                "Inception", 101, "Dream", "2010-07-16", 88, "/p.jpg");

        MovieDetailDataAccessInterface dao =
                new MovieDetailDataAccessInterface() {
                    @Override
                    public Movie getMovieById(int id) {
                        return movie;
                    }

                    @Override
                    public String getNetflixUrl(int id) {
                        return "https://netflix.com/101";
                    }

                    @Override
                    public List<Movie> getSimilarMovies(int id) {
                        return Collections.emptyList();
                    }
                };

        MovieDetailOutputBoundary presenter =
                new MovieDetailOutputBoundary() {
                    @Override
                    public void prepareSuccessView(MovieDetailOutputData data) {
                        assertEquals(101, data.getMovieID());
                        assertEquals("Inception", data.getName());
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Should not fail");
                    }
                };

        MovieDetailInteractor interactor =
                new MovieDetailInteractor(dao, presenter);
        interactor.execute(new MovieDetailInputData(101));
    }

    @Test
    void testMovieNotFound() {
        MovieDetailDataAccessInterface dao =
                new MovieDetailDataAccessInterface() {
                    @Override
                    public Movie getMovieById(int id) {
                        return null;
                    }

                    @Override
                    public String getNetflixUrl(int id) {
                        return null;
                    }

                    @Override
                    public List<Movie> getSimilarMovies(int id) {
                        return null;
                    }
                };

        MovieDetailOutputBoundary presenter =
                new MovieDetailOutputBoundary() {
                    @Override
                    public void prepareSuccessView(MovieDetailOutputData data) {
                        fail("Should not succeed");
                    }

                    @Override
                    public void prepareFailView(String error) {
                        assertEquals("Movie not found for ID: 999", error);
                    }
                };

        MovieDetailInteractor interactor =
                new MovieDetailInteractor(dao, presenter);
        interactor.execute(new MovieDetailInputData(999));
    }
}