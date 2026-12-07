package use_case.log_workout.add_exercise;


import data_access.WorkoutDraftDataAccessInterface;
import entity.Exercise;
import entity.Workout;
import entity.WorkoutDraft;
import use_case.log_workout.ExerciseData;
import use_case.log_workout.WorkoutData;
import use_case.log_workout.WorkoutDraftData;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles adding an exercise to the current workout draft.
 */
public class AddExerciseInteractor implements AddExerciseInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final AddExerciseOutputBoundary workoutPresenter;

    /**
     * Creates an AddExerciseInteractor with the given dependencies.
     *
     * @param workoutDraftDataAccess the data access interface for workout drafts
     * @param workoutPresenter the output boundary for presenting the result
     */
    public AddExerciseInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            AddExerciseOutputBoundary workoutPresenter) {

        if (workoutDraftDataAccess == null) {
            throw new IllegalArgumentException(
                    "Workout draft data access cannot be null.");
        }

        if (workoutPresenter == null) {
            throw new IllegalArgumentException(
                    "Workout presenter cannot be null.");
        }

        this.workoutDraftDataAccess = workoutDraftDataAccess;
        this.workoutPresenter = workoutPresenter;
    }

    /**
     * Adds the selected exercise to the current workout draft.
     *
     * @param inputData the input data containing the selected exercise
     */
    @Override
    public void execute(AddExerciseInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView(
                    "Exercise input data cannot be null.");
            return;
        }

        String exerciseName = inputData.getExerciseName();
        if (exerciseName == null || exerciseName.isBlank()) {
            workoutPresenter.prepareFailView("Exercise name cannot be empty.");
            return;
        }

        final Exercise exercise;
        try {
            exercise = inputData.getExercise();
        } catch (IllegalArgumentException exception) {
            String message = exception.getMessage();
            workoutPresenter.prepareFailView(message == null || message.isBlank()
                    ? "Invalid exercise details." : message);
            return;
        }

        if (exercise == null) {
            workoutPresenter.prepareFailView(
                    "Selected exercise cannot be null.");
            return;
        }

        WorkoutDraft draft = workoutDraftDataAccess.getDraft();

        if (draft == null) {
            workoutPresenter.prepareFailView(
                    "No active workout draft exists.");
            return;
        }

        Workout currentWorkout = draft.getWorkout();

        List<Exercise> exercises =
                new ArrayList<>(currentWorkout.getExercises());

        exercises.add(exercise);

        Workout updatedWorkout = new Workout(
                currentWorkout.getName(),
                currentWorkout.getLoggedAt(),
                exercises
        );

        WorkoutDraft updatedDraft = new WorkoutDraft(
                updatedWorkout,
                draft.isNewWorkout(),
                draft.getOriginalDateTime()
        );

        workoutDraftDataAccess.saveDraft(updatedDraft);

        AddExerciseOutputData outputData =
                new AddExerciseOutputData(convertToData(updatedDraft));

        workoutPresenter.prepareSuccessView(outputData);
    }

    /**
     * Converts a WorkoutDraft entity into its corresponding data wrapper.
     *
     * @param draft the workout draft entity to convert
     * @return the workout draft represented as data wrappers
     */
    private WorkoutDraftData convertToData(WorkoutDraft draft) {

        Workout workout = draft.getWorkout();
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

        return new WorkoutDraftData(
                workoutData,
                draft.isNewWorkout(),
                draft.getOriginalDateTime()
        );
    }
}