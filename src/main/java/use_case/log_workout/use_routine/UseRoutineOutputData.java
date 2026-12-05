package use_case.log_workout.use_routine;

import entity.Exercise;
import entity.WorkoutDraft;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    public LocalDateTime getWorkoutLogTime() {
        return workoutDraft.getOriginalDateTime();
    }

    // TODO: TEMPORARY FIX FOR LACK OF WorkoutDraftData WRAPPER FOR WorkoutDraft ENTITY
    public List<String> getExercises() {
        List<String> exerciseNames = new ArrayList<>();
        for (Exercise exercise: workoutDraft.getWorkout().getExercises()) {
            exerciseNames.add(exercise.getName());
        }
        return exerciseNames;
    }
}
