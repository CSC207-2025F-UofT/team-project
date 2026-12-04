package workout.use_cases.remove_exercise;

/**
 * The Input Data for the Remove WorkoutExercise Use Case.
 */
public class RemoveWorkoutExerciseInputData {

    private final int workoutExerciseIndex;

    /**
     * Creates RemoveWorkoutExerciseInputData with the index of the entry to remove.
     *
     * @param workoutExerciseIndex the index of the WorkoutExercise to remove
     */
    public RemoveWorkoutExerciseInputData(int workoutExerciseIndex) {
        this.workoutExerciseIndex = workoutExerciseIndex;
    }

    /**
     * Returns the index of the WorkoutExercise to remove.
     *
     * @return the index of the WorkoutExercise
     */
    int getWorkoutExerciseIndex() {
        return workoutExerciseIndex;
    }
}
