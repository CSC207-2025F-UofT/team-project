package use_case.log_workout;

import data_access.SearchExerciseDataAccessInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.exercise.search_exercise.SearchExerciseInputData;
import use_case.exercise.search_exercise.SearchExerciseInteractor;
import use_case.exercise.search_exercise.SearchExerciseOutputBoundary;
import use_case.exercise.search_exercise.SearchExerciseOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchExerciseInteractorTest {

    private List<String> availableExercises;
    private SearchExerciseInteractor interactor;

    private SearchExerciseOutputData outputData;
    private String errorMessage;
    private String searchedQuery;

    @BeforeEach
    void setUp() {
        availableExercises = new ArrayList<>();

        SearchExerciseDataAccessInterface searchDataAccess =
                new SearchExerciseDataAccessInterface() {
                    @Override
                    public List<String> searchExercises(String query) {
                        searchedQuery = query;

                        List<String> matchingExercises = new ArrayList<>();

                        for (String exerciseName : availableExercises) {
                            if (exerciseName.toLowerCase()
                                    .contains(query.toLowerCase())) {
                                matchingExercises.add(exerciseName);
                            }
                        }

                        return matchingExercises;
                    }

                    @Override
                    public List<String> searchExerciseInstructions(String query) {
                        return new ArrayList<>();
                    }
                };

        SearchExerciseOutputBoundary outputBoundary =
                new SearchExerciseOutputBoundary() {
                    @Override
                    public void prepareSuccessView(SearchExerciseOutputData data) {
                        outputData = data;
                    }

                    @Override
                    public void prepareFailView(String error) {
                        errorMessage = error;
                    }
                };

        interactor = new SearchExerciseInteractor(
                searchDataAccess,
                outputBoundary
        );
    }

    @Test
    void testSearchExercisesSuccessfully() {
        availableExercises.add("Bench Press");
        availableExercises.add("Incline Bench Press");
        availableExercises.add("Squat");

        interactor.execute(new SearchExerciseInputData("Bench", "LogWorkout"));

        assertNotNull(outputData);
        assertNull(errorMessage);

        assertEquals("Bench", searchedQuery);

        List<String> results = outputData.getExercises();

        assertEquals(2, results.size());
        assertEquals("Bench Press", results.get(0));
        assertEquals("Incline Bench Press", results.get(1));
    }

    @Test
    void testSearchWithNoMatchingExercises() {
        availableExercises.add("Squat");
        availableExercises.add("Deadlift");

        interactor.execute(new SearchExerciseInputData("Bench", "LogWorkout"));

        assertNotNull(outputData);
        assertNull(errorMessage);

        assertEquals("Bench", searchedQuery);
        assertTrue(outputData.getExercises().isEmpty());
    }

    @Test
    void testNullInputData() {
        interactor.execute(null);

        assertNull(outputData);
        assertEquals("Search input cannot be null.", errorMessage);

        // Verify that no search was performed.
        assertNull(searchedQuery);
    }

    @Test
    void testNullSearchQuery() {
        interactor.execute(new SearchExerciseInputData(null, "LogWorkout"));

        assertNull(outputData);
        assertEquals("Please enter an exercise name.", errorMessage);

        // Verify that no search was performed.
        assertNull(searchedQuery);
    }

    @Test
    void testBlankSearchQuery() {
        interactor.execute(new SearchExerciseInputData("   ", "LogWorkout"));

        assertNull(outputData);
        assertEquals("Please enter an exercise name.", errorMessage);

        // Verify that no search was performed.
        assertNull(searchedQuery);
    }

    @Test
    void testSearchReturnsNull() {
        SearchExerciseDataAccessInterface failingSearchDataAccess =
                new SearchExerciseDataAccessInterface() {
                    @Override
                    public List<String> searchExercises(String query) {
                        return null;
                    }

                    @Override
                    public List<String> searchExerciseInstructions(String query) {
                        return new ArrayList<>();
                    }
                };

        SearchExerciseOutputBoundary testOutputBoundary =
                new SearchExerciseOutputBoundary() {
                    @Override
                    public void prepareSuccessView(SearchExerciseOutputData data) {
                        outputData = data;
                    }

                    @Override
                    public void prepareFailView(String error) {
                        errorMessage = error;
                    }
                };

        interactor = new SearchExerciseInteractor(
                failingSearchDataAccess,
                testOutputBoundary
        );

        interactor.execute(new SearchExerciseInputData("Bench", "LogWorkout"));

        assertNull(outputData);
        assertEquals(
                "Unable to search for exercises.",
                errorMessage
        );
    }

    @Test
    void testNullExerciseSearchDataAccess() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchExerciseInteractor(
                        null,
                        null
                )
        );
    }

    @Test
    void testNullOutputBoundary() {
        SearchExerciseDataAccessInterface validSearchDataAccess =
                new SearchExerciseDataAccessInterface() {
                    @Override
                    public List<String> searchExercises(String query) {
                        return new ArrayList<>();
                    }

                    @Override
                    public List<String> searchExerciseInstructions(String query) {
                        return new ArrayList<>();
                    }
                };

        assertThrows(IllegalArgumentException.class, () ->
                new SearchExerciseInteractor(
                        validSearchDataAccess,
                        null
                )
        );
    }
}
