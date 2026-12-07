package use_case.log_workout.add_exercise;

import use_case.log_workout.WorkoutDraftData;

/**
 * The Output Data for the Add Exercise Use Case.
 */
public class AddExerciseOutputData {

    private final WorkoutDraftData workoutDraft;

    /**
     * Creates AddExerciseOutputData with the updated workout draft.
     *
     * @param workoutDraft the updated workout draft
     */
    public AddExerciseOutputData(WorkoutDraftData workoutDraft) {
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