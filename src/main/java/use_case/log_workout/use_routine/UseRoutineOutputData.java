package use_case.log_workout.use_routine;

import entity.WorkoutDraft;

/**
 * Holds the output data after creating a workout from a routine.
 */
public class UseRoutineOutputData {

    private final WorkoutDraft workoutDraft;

    public UseRoutineOutputData(WorkoutDraft workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    public WorkoutDraft getWorkoutDraft() {
        return workoutDraft;
    }
}
