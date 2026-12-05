package use_case.log_workout.use_routine;

import data_access.WorkoutDraftDataAccessInterface;
import entity.Exercise;
import entity.Routine;
import entity.Workout;
import entity.WorkoutDraft;
import use_case.routine.RoutineRepository;
import use_case.log_workout.ExerciseData;
import use_case.log_workout.WorkoutData;
import use_case.log_workout.WorkoutDraftData;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UseRoutineInteractor implements UseRoutineInputBoundary {

    private final RoutineRepository routineRepository;
    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final UseRoutineOutputBoundary outputBoundary;

    public UseRoutineInteractor(
            RoutineRepository routineRepository,
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            UseRoutineOutputBoundary outputBoundary) {
        this.routineRepository = routineRepository;
        this.workoutDraftDataAccess = workoutDraftDataAccess;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(UseRoutineInputData inputData) {
        if (inputData == null || inputData.getRoutineId() == null
                || inputData.getRoutineId().isBlank()) {
            outputBoundary.prepareFailView("Invalid routine ID.");
            return;
        }

        Routine routine = routineRepository.findById(inputData.getRoutineId());

        if (routine == null) {
            outputBoundary.prepareFailView("Routine not found.");
            return;
        }

        LocalDateTime dateTime = LocalDateTime.now();

        // Retrieve the current draft, if one exists.
        WorkoutDraft existingDraft = workoutDraftDataAccess.getDraft();

        List<Exercise> exercises = new ArrayList<>();

        // Preserve the exercises already in the current workout.
        if (existingDraft != null) {
            exercises.addAll(existingDraft.getWorkout().getExercises());
        }

        // Append the exercises from the selected routine.
        for (String exerciseName : routine.getExercises()) {
            Exercise exercise = new Exercise(exerciseName, dateTime, 0, 0, 0);
            exercises.add(exercise);
        }

        Workout workout;
        WorkoutDraft draft;

        if (existingDraft != null) {
            // Change the workout name only if the user requested it.
            String workoutName = inputData.shouldChangeWorkoutName()
                    ? routine.getName()
                    : existingDraft.getWorkout().getName();

            workout = new Workout(
                    workoutName,
                    existingDraft.getWorkout().getLoggedAt(),
                    exercises
            );

            // Preserve the existing draft's metadata.
            draft = new WorkoutDraft(
                    workout,
                    existingDraft.isNewWorkout(),
                    existingDraft.getOriginalDateTime()
            );
        } else {
            // No existing draft: create a new workout using the routine.
            workout = new Workout(routine.getName(), dateTime, exercises);
            draft = new WorkoutDraft(workout, true, null);
        }

        workoutDraftDataAccess.saveDraft(draft);

        // Convert all exercises in the updated workout to output data.
        List<ExerciseData> exerciseDataList = new ArrayList<>();

        for (Exercise exercise : workout.getExercises()) {
            exerciseDataList.add(new ExerciseData(
                    exercise.getName(),
                    exercise.getSets(),
                    exercise.getRepsOrDistance(),
                    exercise.getWeightOrTime()
            ));
        }

        WorkoutData workoutData = new WorkoutData(
                workout.getName(),
                workout.getLoggedAt(),
                exerciseDataList
        );

        WorkoutDraftData workoutDraftData = new WorkoutDraftData(
                workoutData,
                draft.isNewWorkout(),
                draft.getOriginalDateTime()
        );

        outputBoundary.prepareSuccessView(
                new UseRoutineOutputData(workoutDraftData));
    }
}
