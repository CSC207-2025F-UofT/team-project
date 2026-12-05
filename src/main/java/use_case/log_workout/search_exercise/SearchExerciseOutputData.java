package use_case.log_workout.search_exercise;

import java.util.ArrayList;
import java.util.List;

/**
 * The Output Data for the Search Exercise Use Case.
 */
public class SearchExerciseOutputData {

    private final List<String> exercises;

    /**
     * Creates SearchExerciseOutputData with the matching exercise names.
     *
     * @param exercises the list of matching exercise names
     */
    // Make copies of the list to prevent the presenter or another class
    // from accidentally changing the list stored inside the output data.
    public SearchExerciseOutputData(List<String> exercises) {
        this.exercises = new ArrayList<>(exercises);
    }

    /**
     * Returns the matching exercise names.
     *
     * @return a copy of the matching exercise names
     */
    public List<String> getExercises() {
        return new ArrayList<>(exercises);
    }
}
