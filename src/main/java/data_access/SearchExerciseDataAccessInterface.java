package data_access;

import java.util.List;

/**
 * Data Access Interface for searching exercises.
 */
public interface SearchExerciseDataAccessInterface {

    /**
     * Searches for exercises whose names partially match the given query.
     *
     * @param query the exercise name or partial name to search for
     * @return a list of matching exercise names
     */
    List<String> searchExercises(String query);

    List<String> searchExerciseInstructions(String query);
}