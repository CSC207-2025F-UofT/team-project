package data_access;

import use_case.exercise.ExerciseCatalogGateway;

import java.util.List;

/**
 * Data Access Object for searching exercises using the ExerciseDB API.
 */
public class SearchExerciseDataAccessObject implements SearchExerciseDataAccessInterface {

    private final ExerciseCatalogGateway exerciseCatalogGateway;

    /**
     * Creates a SearchExerciseDataAccessObject with its required gateway.
     *
     * @param exerciseCatalogGateway the gateway used to retrieve exercises
     */
    public SearchExerciseDataAccessObject(
            ExerciseCatalogGateway exerciseCatalogGateway) {

        if (exerciseCatalogGateway == null) {
            throw new IllegalArgumentException(
                    "Exercise catalog gateway cannot be null.");
        }

        this.exerciseCatalogGateway = exerciseCatalogGateway;
    }

    /**
     * Searches for exercises whose names partially match the given query.
     *
     * @param query the exercise name or partial name to search for
     * @return a list of matching exercise names
     */
    @Override
    public List<String> searchExercises(String query) {
        return exerciseCatalogGateway.searchExercises(query);
    }

    @Override
    public List<String> searchExerciseInstructions(String query) {
        return exerciseCatalogGateway.getExerciseInstructions(query);
    }
}