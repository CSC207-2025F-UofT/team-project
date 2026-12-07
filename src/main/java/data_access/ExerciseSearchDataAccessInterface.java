package data_access;

import entity.Exercise;
import java.util.List;

/**
 * Data Access Interface for searching exercises.
 */
public interface ExerciseSearchDataAccessInterface {

    /**
     * Searches for exercises whose names partially match the given query.
     *
     * @param query the exercise name or partial name to search for
     * @return a list of matching exercises
     */
    List<Exercise> searchExercises(String query);
}
