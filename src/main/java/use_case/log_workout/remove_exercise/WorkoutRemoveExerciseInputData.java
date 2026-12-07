package use_case.log_workout.remove_exercise;

/**
 * The Input Data for the Remove Exercise Use Case.
 */
public class WorkoutRemoveExerciseInputData {

    private final int exerciseIndex;

    /**
     * Creates RemoveExerciseInputData with the index of the exercise to remove.
     *
     * @param exerciseIndex the index of the exercise to remove
     */
    public WorkoutRemoveExerciseInputData(int exerciseIndex) {
        this.exerciseIndex = exerciseIndex;
    }

    /**
     * Returns the index of the exercise to remove.
     *
     * @return the index of the exercise
     */
    public int getExerciseIndex() {
        return exerciseIndex;
    }
}
