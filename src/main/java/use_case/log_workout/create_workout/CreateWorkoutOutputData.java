package use_case.log_workout.create_workout;

import use_case.log_workout.WorkoutDraftData;

/**
 * The Output Data for the Create Workout Use Case.
 */
public class CreateWorkoutOutputData {

    private final WorkoutDraftData workoutDraft;

    /**
     * Creates CreateWorkoutOutputData containing the workout draft.
     *
     * @param workoutDraft the workout draft to present
     */
    public CreateWorkoutOutputData(WorkoutDraftData workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    /**
     * Returns the workout draft.
     *
     * @return the workout draft
     */
    public WorkoutDraftData getWorkoutDraft() {
        return workoutDraft;
    }
}