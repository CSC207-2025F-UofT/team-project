package use_case.log_workout.add_exercise;

import entity.Exercise;

/**
 * The Input Data for the Add Exercise Use Case.
 */
public class AddExerciseInputData {

    private final Exercise exercise;

    /**
     * Creates AddExerciseInputData with the selected exercise.
     *
     * @param exercise the exercise selected by the user
     */
    public AddExerciseInputData(Exercise exercise) {
        this.exercise = exercise;
    }

    /**
     * Returns the selected exercise.
     *
     * @return the selected exercise
     */
    public Exercise getExercise() {
        return exercise;
    }
}
