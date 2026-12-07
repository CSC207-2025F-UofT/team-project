package SearchUseCaseTests;

import data_access.MovieDataAccessObject;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import use_case.Search.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchTest {

    @Test
    void successTest() {
        SearchInputData inputData = new SearchInputData("Now you see me");
        SearchMovieDataAccessInterface searchMovieDataAccessInterface
                = new MovieDataAccessObject();

        MovieDataAccessObject testResults = new MovieDataAccessObject();
        final List<String[]> moviesOutputList
                = testResults.getMovie("Now you see me");

        String[][] outputList = new String[moviesOutputList.size()][];
        int index = 0;
        //{name, release date, poster path, movie id}
        for (String[] movie: moviesOutputList) {
            outputList[index] = new String[]{
                    movie[0],
                    movie[2],
                    "https://image.tmdb.org/t/p/w500" + movie[4],
                    movie[3]};
            index++;
        }

        // This creates a successPresenter that tests whether the test case is as we expect.
        SearchInputBoundary interactor = getSearchInputBoundary(outputList, searchMovieDataAccessInterface);
        interactor.execute(inputData);
    }

    @NotNull
    private static SearchInputBoundary getSearchInputBoundary(
            String[][] outputList, SearchMovieDataAccessInterface searchMovieDataAccessInterface) {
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

        return new SearchInteractor(searchMovieDataAccessInterface, successPresenter);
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