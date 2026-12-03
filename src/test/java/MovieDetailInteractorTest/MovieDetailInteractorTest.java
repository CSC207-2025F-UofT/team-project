package MovieDetailInteractorTest;

import entities.Movie;
import org.junit.jupiter.api.Test;
import use_case.Detail.DetailDataAccessInterface;
import use_case.Detail.DetailInputData;
import use_case.Detail.DetailInteractor;
import use_case.Detail.DetailOutputBoundary;
import use_case.Detail.DetailOutputData;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class MovieDetailInteractorTest {

    @Test
    void testSuccess() {
        Movie movie = new Movie(
                "Inception", 101, "Dream", "2010-07-16", 88, "/p.jpg");

        DetailDataAccessInterface dao =
                new DetailDataAccessInterface() {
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

        DetailOutputBoundary presenter =
                new DetailOutputBoundary() {
                    @Override
                    public void prepareSuccessView(DetailOutputData data) {
                        assertEquals(101, data.getMovieID());
                        assertEquals("Inception", data.getName());
                    }

                    @Override
                    public void prepareFailView(String error) {
                        fail("Should not fail");
                    }
                };

        DetailInteractor interactor =
                new DetailInteractor(dao, presenter);
        interactor.execute(new DetailInputData(101));
    }

    @Test
    void testMovieNotFound() {
        DetailDataAccessInterface dao =
                new DetailDataAccessInterface() {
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

        DetailOutputBoundary presenter =
                new DetailOutputBoundary() {
                    @Override
                    public void prepareSuccessView(DetailOutputData data) {
                        fail("Should not succeed");
                    }

                    @Override
                    public void prepareFailView(String error) {
                        assertEquals("Movie not found for ID: 999", error);
                    }
                };

        DetailInteractor interactor =
                new DetailInteractor(dao, presenter);
        interactor.execute(new DetailInputData(999));
    }
}