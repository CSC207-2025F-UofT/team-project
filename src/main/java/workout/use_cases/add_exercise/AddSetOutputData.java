package workout.use_cases.add_exercise;

import workout.entities.WorkoutDraft;

/**
 * Holds the output data produced after successfully adding a set.
 */
public class AddSetOutputData {

    private final WorkoutDraft workoutDraft;

    /**
     * Constructs output data containing the updated workout draft.
     *
     * @param workoutDraft the updated workout draft
     */
    public AddSetOutputData(WorkoutDraft workoutDraft) {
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