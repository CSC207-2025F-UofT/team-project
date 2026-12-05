package use_case.log_workout.remove_exercise;

import entity.WorkoutDraft;

/**
 * The Output Data for the Remove Exercise Use Case.
 */
public class RemoveExerciseOutputData {

    private final WorkoutDraft workoutDraft;

    /**
     * Creates RemoveExerciseOutputData with the updated workout draft.
     *
     * @param workoutDraft the updated workout draft
     */
    public RemoveExerciseOutputData(WorkoutDraft workoutDraft) {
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
