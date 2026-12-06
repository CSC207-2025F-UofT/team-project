package use_case.log_workout.add_exercise;

import entity.Exercise;

import java.time.LocalDateTime;

/**
 * The Input Data for the Add Exercise Use Case.
 */
public class AddExerciseInputData {

    private final Exercise exercise;

    /**
     * Creates AddExerciseInputData with the selected exercise.
     *
     * @param exerciseName the name of the exercise selected by the user
     * @param startDateTime the start time of the exercise
     * @param sets the number of sets for this exercise
     * @param repsOrDistance the reps or distance of this exercise
     * @param weightOrTime the weight or time of this exercise
     *
     */
    public AddExerciseInputData(String exerciseName, LocalDateTime startDateTime, int sets, double repsOrDistance,
                                double weightOrTime) {
        this.exercise = new Exercise(exerciseName, startDateTime, sets, repsOrDistance, weightOrTime);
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
