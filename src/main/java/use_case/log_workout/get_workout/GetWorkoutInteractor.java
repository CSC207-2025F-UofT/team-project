package use_case.log_workout.get_workout;

import data_access.WorkoutDraftDataAccessInterface;
import entity.Exercise;
import entity.Workout;
import entity.WorkoutDraft;
import use_case.log_workout.ExerciseData;
import use_case.log_workout.WorkoutData;
import use_case.log_workout.WorkoutDraftData;

import java.util.ArrayList;
import java.util.List;

public class GetWorkoutInteractor implements GetWorkoutInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;

    private final GetWorkoutOutputBoundary outputBoundary;

    public GetWorkoutInteractor(WorkoutDraftDataAccessInterface workoutDraftDataAccess, GetWorkoutOutputBoundary outputBoundary) {
        this.workoutDraftDataAccess = workoutDraftDataAccess;
        this.outputBoundary = outputBoundary;
    }
    public void execute() {
        Workout existingWorkout = workoutDraftDataAccess.getDraft().getWorkout();

        List<ExerciseData> exerciseDataList = new ArrayList<>();

        for (Exercise exercise : existingWorkout.getExercises()) {
            exerciseDataList.add(new ExerciseData(
                    exercise.getName(),
                    exercise.getSets(),
                    exercise.getRepsOrDistance(),
                    exercise.getWeightOrTime()
            ));
        }

        WorkoutData workoutData = new WorkoutData(
                existingWorkout.getName(),
                existingWorkout.getLoggedAt(),
                exerciseDataList
        );

        WorkoutDraftData workoutDraftData = new WorkoutDraftData(
                workoutData,
                workoutDraftDataAccess.getDraft().isNewWorkout(),
                workoutDraftDataAccess.getDraft().getOriginalDateTime()
        );

        GetWorkoutOutputData outputData = new GetWorkoutOutputData(workoutDraftData);
        outputBoundary.prepareSuccessView(outputData);
    }

}
