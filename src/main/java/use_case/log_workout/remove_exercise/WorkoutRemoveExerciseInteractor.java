package use_case.log_workout.remove_exercise;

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
 * Handles removing an exercise from the current workout draft.
 */
public class WorkoutRemoveExerciseInteractor implements WorkoutRemoveExerciseInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final WorkoutRemoveExerciseOutputBoundary workoutPresenter;

    /**
     * Creates a RemoveExerciseInteractor with its required dependencies.
     *
     * @param workoutDraftDataAccess the data access object used to retrieve and save the draft
     * @param workoutPresenter the output boundary for the removal result
     */
    public WorkoutRemoveExerciseInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            WorkoutRemoveExerciseOutputBoundary workoutPresenter) {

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
     * Removes the exercise at the specified index from the active draft.
     *
     * @param inputData the input data containing the index of the exercise to remove
     */
    @Override
    public void execute(WorkoutRemoveExerciseInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView("Removal input cannot be null.");
            return;
        }

        WorkoutDraft draft = workoutDraftDataAccess.getDraft();

        if (draft == null) {
            workoutPresenter.prepareFailView("No active workout draft exists.");
            return;
        }

        Workout currentWorkout = draft.getWorkout();
        int index = inputData.getExerciseIndex();

        List<Exercise> exercises =
                new ArrayList<>(currentWorkout.getExercises());

        if (index < 0 || index >= exercises.size()) {
            workoutPresenter.prepareFailView("Invalid exercise selection.");
            return;
        }

        exercises.remove(index);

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

        workoutPresenter.prepareSuccessView(
                new WorkoutRemoveExerciseOutputData(convertToData(updatedDraft))
        );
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