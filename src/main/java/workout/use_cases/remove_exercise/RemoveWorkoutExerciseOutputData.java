package workout.use_cases.remove_exercise;

import workout.entities.WorkoutDraft;

/**
 * The Output Data for the Remove WorkoutExercise Use Case.
 */
public class RemoveWorkoutExerciseOutputData {

    private final WorkoutDraft workoutDraft;

    /**
     * Creates RemoveWorkoutExerciseOutputData with the updated workout draft.
     *
     * @param workoutDraft the updated workout draft
     */
    public RemoveWorkoutExerciseOutputData(WorkoutDraft workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    /**
     * Returns the updated workout draft.
     *
     * @return the updated workout draft
     */
    public WorkoutDraft getWorkoutDraft() {
        return workoutDraft;
    }
}