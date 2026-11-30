package SearchUseCaseTests;

import data_access.MovieDataAccessObject;
import entities.Movie;
import org.junit.jupiter.api.Test;
import use_case.Search.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchTest{

    @Test
    void successTest() {
        SearchInputData inputData = new SearchInputData("Now you see me");
        SearchMovieDataAccessInterface searchMovieDataAccessInterface = new MovieDataAccessObject();

        MovieDataAccessObject testResults = new MovieDataAccessObject();
        final List<Movie> movies = testResults.getMovie("Now you see me");

        String[][] outputList = new String[movies.size()][];
        int index = 0;
        for(Movie movie: movies){
            outputList[index] = new String[] {movie.getName(), movie.getReleaseDate(), movie.getPosterPath(), String.valueOf(movie.getMovieID())};
            index++;
        }

        // This creates a successPresenter that tests whether the test case is as we expect.
        SearchOutputBoundary successPresenter = new SearchOutputBoundary() {
            @Override
            public void prepareSuccessView(SearchOutputData searchResults) {
                assertArrayEquals(searchResults.getOutputList(), outputList);
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        SearchInputBoundary interactor = new SearchInteractor(searchMovieDataAccessInterface, successPresenter);
        interactor.execute(inputData);
    }


    @Test
    void failureMovieDoesNotExist() {
        SearchInputData inputData = new SearchInputData("_");
        SearchMovieDataAccessInterface searchMovieDataAccessInterface = new MovieDataAccessObject();


        // This creates a presenter that tests whether the test case is as we expect.
        SearchOutputBoundary failurePresenter = new SearchOutputBoundary(){
            @Override
            public void prepareSuccessView(SearchOutputData searchResults){
                // this should never be reached since the test case should fail
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("No Movies Found!", error);
            }
        };

        SearchInputBoundary interactor = new SearchInteractor(searchMovieDataAccessInterface, failurePresenter);
        interactor.execute(inputData);
    }

    @Test
    void blankTitleDoesNotExist() {
        SearchInputData inputData = new SearchInputData(" ");
        SearchMovieDataAccessInterface searchMovieDataAccessInterface = new MovieDataAccessObject();


        // This creates a presenter that tests whether the test case is as we expect.
        SearchOutputBoundary failurePresenter = new SearchOutputBoundary(){
            @Override
            public void prepareSuccessView(SearchOutputData searchResults){
                // this should never be reached since the test case should fail
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Please enter a valid movie title", error);
            }
        };

        SearchInputBoundary interactor = new SearchInteractor(searchMovieDataAccessInterface, failurePresenter);
        interactor.execute(inputData);
    }


}