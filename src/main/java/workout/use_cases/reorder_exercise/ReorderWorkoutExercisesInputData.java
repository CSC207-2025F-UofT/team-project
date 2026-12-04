package workout.use_cases.reorder_exercise;

/**
 * The Input Data for the Reorder WorkoutExercises Use Case.
 */
public class ReorderWorkoutExercisesInputData {

    private final int currentIndex;
    private final int newIndex;

    /**
     * Creates ReorderWorkoutExercisesInputData with the current and new indices.
     *
     * @param currentIndex the current index of the WorkoutExercise
     * @param newIndex the desired final index of the WorkoutExercise
     */
    public ReorderWorkoutExercisesInputData(int currentIndex, int newIndex) {
        this.currentIndex = currentIndex;
        this.newIndex = newIndex;
    }

    /**
     * Returns the current index of the WorkoutExercise.
     *
     * @return the current index
     */
    int getCurrentIndex() {
        return currentIndex;
    }

    /**
     * Returns the desired final index of the WorkoutExercise.
     *
     * @return the new index
     */
    int getNewIndex() {
        return newIndex;
    }
}