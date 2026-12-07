package use_case.log_workout.use_routine;

import use_case.log_workout.WorkoutDraftData;

import java.util.List;

public class UseRoutineOutputData {

    private final WorkoutDraftData workoutDraft;

    private final List<String> exerciseNames;

    public UseRoutineOutputData(WorkoutDraftData workoutDraft,  List<String> exerciseNames) {
        this.workoutDraft = workoutDraft;
        this.exerciseNames = exerciseNames;
    }

    public WorkoutDraftData getWorkoutDraft() {
        return workoutDraft;
    }

    public List<String> getExercises() {
        return exerciseNames;
    }
}