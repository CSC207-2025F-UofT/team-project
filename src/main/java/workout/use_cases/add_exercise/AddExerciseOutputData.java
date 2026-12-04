package workout.use_cases.add_exercise;

import workout.entities.WorkoutDraft;

/**
 * The Output Data for the Add Exercise Use Case.
 */
public class AddExerciseOutputData {

    private final WorkoutDraft workoutDraft;

    /**
     * Creates AddExerciseOutputData with the updated workout draft.
     *
     * @param workoutDraft the updated workout draft
     */
    public AddExerciseOutputData(WorkoutDraft workoutDraft) {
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