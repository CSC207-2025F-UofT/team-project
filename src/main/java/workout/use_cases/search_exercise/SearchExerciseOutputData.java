package workout.use_cases.search_exercise;

import workout.entities.Exercise;

import java.util.ArrayList;
import java.util.List;

/**
 * The Output Data for the Search Exercise Use Case.
 */
public class SearchExerciseOutputData {

    private final List<Exercise> exercises;

    /**
     * Creates SearchExerciseOutputData with the matching exercises.
     *
     * @param exercises the list of matching exercises
     */
    // Make copies of the list to prevent the presenter or another class
    // from accidentally changing the list stored inside the output data.
    public SearchExerciseOutputData(List<Exercise> exercises) {
        this.exercises = new ArrayList<>(exercises);
    }

    /**
     * Returns the matching exercises.
     *
     * @return a copy of the matching exercises
     */
    public List<Exercise> getExercises() {
        return new ArrayList<>(exercises);
    }
}
