package use_case.log_workout.add_exercise;


import data_access.WorkoutDraftDataAccessInterface;
import entity.Exercise;
import entity.Workout;
import entity.WorkoutDraft;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles adding an exercise to the current workout draft.
 */
public class AddExerciseInteractor implements AddExerciseInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final AddExerciseOutputBoundary workoutPresenter;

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

        Exercise exercise = inputData.getExercise();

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
                new AddExerciseOutputData(updatedDraft);

        workoutPresenter.prepareSuccessView(outputData);
    }
}
