package workout.use_cases.reorder_exercise;

import workout.data_access.WorkoutDraftDataAccessInterface;
import workout.entities.WorkoutDraft;

/**
 * Handles reordering WorkoutExercises in the current workout draft.
 */
public class ReorderWorkoutExercisesInteractor implements ReorderWorkoutExercisesInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final ReorderWorkoutExercisesOutputBoundary workoutPresenter;

    /**
     * Creates a ReorderWorkoutExercisesInteractor with its required dependencies.
     *
     * @param workoutDraftDataAccess the data access object for the current workout draft
     * @param workoutPresenter the presenter for the Reorder WorkoutExercises Use Case
     */
    public ReorderWorkoutExercisesInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            ReorderWorkoutExercisesOutputBoundary workoutPresenter) {

        if (workoutDraftDataAccess == null) {
            throw new IllegalArgumentException("WorkoutDraftDataAccessInterface cannot be null.");
        }

        if (workoutPresenter == null) {
            throw new IllegalArgumentException("ReorderWorkoutExercisesOutputBoundary cannot be null.");
        }

        this.workoutDraftDataAccess = workoutDraftDataAccess;
        this.workoutPresenter = workoutPresenter;
    }

    /**
     * Reorders a WorkoutExercise in the current workout draft.
     *
     * @param inputData the input data containing the current and new indices
     */
    @Override
    public void execute(ReorderWorkoutExercisesInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView("Input data cannot be null.");
            return;
        }

        WorkoutDraft draft = workoutDraftDataAccess.getDraft();

        if (draft == null) {
            workoutPresenter.prepareFailView("No active workout draft exists.");
            return;
        }

        int currentIndex = inputData.getCurrentIndex();
        int newIndex = inputData.getNewIndex();

        int numberOfExercises = draft.getWorkout().getWorkoutExercises().size();

        if (currentIndex < 0 || currentIndex >= numberOfExercises) {
            workoutPresenter.prepareFailView("Invalid current exercise index.");
            return;
        }

        if (newIndex < 0 || newIndex >= numberOfExercises) {
            workoutPresenter.prepareFailView("Invalid new exercise index.");
            return;
        }

        draft.getWorkout().reorderWorkoutExercises(currentIndex, newIndex);

        workoutDraftDataAccess.saveDraft(draft);

        workoutPresenter.prepareSuccessView(new ReorderWorkoutExercisesOutputData(draft));
    }
}