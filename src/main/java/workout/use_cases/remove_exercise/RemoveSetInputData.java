package workout.use_cases.remove_exercise;

/**
 * Holds the input data required to remove a set from a workout exercise.
 */
public class RemoveSetInputData {

    private final int workoutExerciseIndex;
    private final int setIndex;

    /**
     * Constructs input data for removing a set.
     *
     * @param workoutExerciseIndex the index of the workout exercise
     * @param setIndex the index of the set to remove
     */
    public RemoveSetInputData(int workoutExerciseIndex, int setIndex) {
        this.workoutExerciseIndex = workoutExerciseIndex;
        this.setIndex = setIndex;
    }

    /**
     * Returns the workout exercise index.
     *
     * @return the workout exercise index
     */
    int getWorkoutExerciseIndex() {
        return workoutExerciseIndex;
    }

    /**
     * Returns the set index.
     *
     * @return the set index
     */
    int getSetIndex() {
        return setIndex;
    }
}
