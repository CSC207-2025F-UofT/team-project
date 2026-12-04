package use_case.log_workout.use_routine;

import use_case.log_workout.WorkoutDraftData;

public class UseRoutineOutputData {

    private final WorkoutDraftData workoutDraft;

    public UseRoutineOutputData(WorkoutDraftData workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    public WorkoutDraftData getWorkoutDraft() {
        return workoutDraft;
    }
}