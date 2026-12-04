package workout.use_cases.create_workout_draft;

import workout.entities.WorkoutDraft;

/**
 * The Output Data for the Create Workout Use Case.
 */
public class CreateWorkoutOutputData {

    private final WorkoutDraft workoutDraft;

    /**
     * Creates CreateWorkoutOutputData containing the workout draft.
     *
     * @param workoutDraft the workout draft to present
     */
    public CreateWorkoutOutputData(WorkoutDraft workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    /**
     * Returns the workout draft.
     *
     * @return the workout draft
     */
    public WorkoutDraft getWorkoutDraft() {
        return workoutDraft;
    }
}