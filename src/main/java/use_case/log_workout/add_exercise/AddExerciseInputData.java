package use_case.log_workout.add_exercise;

import entity.Exercise;

import java.time.LocalDateTime;

/**
 * The Input Data for the Add Exercise Use Case.
 */
public class AddExerciseInputData {

    private final String exerciseName;
    private final LocalDateTime startDateTime;
    private final int sets;
    private final double repsOrDistance;
    private final double weightOrTime;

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
        // Keep raw input so invalid names can reach the interactor and presenter.
        this.exerciseName = exerciseName;
        this.startDateTime = startDateTime;
        this.sets = sets;
        this.repsOrDistance = repsOrDistance;
        this.weightOrTime = weightOrTime;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    /**
     * Constructs the exercise only after the input has reached the interactor.
     * The caller must handle entity validation exceptions.
     *
     * @return the selected exercise
     */
    public Exercise getExercise() {
        return new Exercise(exerciseName, startDateTime, sets, repsOrDistance, weightOrTime);
    }
}
