package workout.use_cases.remove_exercise;

import workout.entities.WorkoutDraft;

/**
 * Holds the output data produced after successfully removing a set.
 */
public class RemoveSetOutputData {

    private final WorkoutDraft workoutDraft;

    /**
     * Constructs output data containing the updated workout draft.
     *
     * @param workoutDraft the updated workout draft
     */
    public RemoveSetOutputData(WorkoutDraft workoutDraft) {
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
