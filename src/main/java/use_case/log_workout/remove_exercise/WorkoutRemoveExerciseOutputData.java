package use_case.log_workout.remove_exercise;

import use_case.log_workout.WorkoutDraftData;

/**
 * The Output Data for the Remove Exercise Use Case.
 */
public class WorkoutRemoveExerciseOutputData {

    private final WorkoutDraftData workoutDraft;

    /**
     * Creates RemoveExerciseOutputData with the updated workout draft.
     *
     * @param workoutDraft the updated workout draft
     */
    public WorkoutRemoveExerciseOutputData(WorkoutDraftData workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    /**
     * Returns the updated workout draft.
     *
     * @return the updated workout draft
     */
    public WorkoutDraftData getWorkoutDraft() {
        return workoutDraft;
    }
}