package workout.use_cases.reorder_exercise;

import workout.entities.WorkoutDraft;

/**
 * The Output Data for the Reorder WorkoutExercises Use Case.
 */
public class ReorderWorkoutExercisesOutputData {

    private final WorkoutDraft workoutDraft;

    /**
     * Creates ReorderWorkoutExercisesOutputData with the updated workout draft.
     *
     * @param workoutDraft the workout draft containing the reordered exercises
     */
    public ReorderWorkoutExercisesOutputData(WorkoutDraft workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    /**
     * Returns the updated workout draft.
     *
     * @return the workout draft
     */
    public WorkoutDraft getWorkoutDraft() {
        return workoutDraft;
    }
}