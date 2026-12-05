package use_case.log_workout.use_routine;

import entity.WorkoutDraft;
import java.util.List;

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

    // TODO: TEMPORARY FIX FOR LACK OF WorkoutDraftData WRAPPER FOR WorkoutDraft ENTITY
    public String getWorkoutLogTime() {
        return workoutDraft.getOriginalDateTime();
    }

    // TODO: TEMPORARY FIX FOR LACK OF WorkoutDraftData WRAPPER FOR WorkoutDraft ENTITY
    public List<String> getExercises() {
        List<String> exerciseNames;
        for (Exercise exercise: workoutDraft.getWorkout().getExercises()) {
            exerciseNames.add(exercise.getName());
        }
        return exerciseNames;
    }
}
