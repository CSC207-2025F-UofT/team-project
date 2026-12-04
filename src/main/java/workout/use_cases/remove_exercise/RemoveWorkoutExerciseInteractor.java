package workout.use_cases.remove_exercise;

import workout.data_access.WorkoutDraftDataAccessInterface;
import workout.entities.WorkoutDraft;

/**
 * Handles removing a WorkoutExercise from the current workout draft.
 */
public class RemoveWorkoutExerciseInteractor implements RemoveWorkoutExerciseInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final RemoveWorkoutExerciseOutputBoundary workoutPresenter;

    /**
     * Creates a RemoveWorkoutExerciseInteractor with its required dependencies.
     *
     * @param workoutDraftDataAccess the data access object used to retrieve and save the draft
     * @param workoutPresenter the presenter that prepares the removal result view
     */
    public RemoveWorkoutExerciseInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            RemoveWorkoutExerciseOutputBoundary workoutPresenter) {

        if (workoutDraftDataAccess == null) {
            throw new IllegalArgumentException("Workout draft data access cannot be null.");
        }

        if (workoutPresenter == null) {
            throw new IllegalArgumentException("Workout presenter cannot be null.");
        }

        this.workoutDraftDataAccess = workoutDraftDataAccess;
        this.workoutPresenter = workoutPresenter;
    }

    /**
     * Removes the WorkoutExercise at the specified index from the active draft.
     *
     * @param inputData the input data containing the index of the WorkoutExercise to remove
     */
    @Override
    public void execute(RemoveWorkoutExerciseInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView("Removal input cannot be null.");
            return;
        }

        WorkoutDraft draft = workoutDraftDataAccess.getDraft();

        if (draft == null) {
            workoutPresenter.prepareFailView("No active workout draft exists.");
            return;
        }

        int index = inputData.getWorkoutExerciseIndex();
        int numberOfExercises = draft.getWorkout().getWorkoutExercises().size();

        if (index < 0 || index >= numberOfExercises) {
            workoutPresenter.prepareFailView("Invalid exercise selection.");
            return;
        }

        draft.getWorkout().removeWorkoutExercise(index);

        workoutDraftDataAccess.saveDraft(draft);

        workoutPresenter.prepareSuccessView(
                new RemoveWorkoutExerciseOutputData(draft)
        );
    }
}