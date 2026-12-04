package workout.use_cases.discard_workout_draft;

import workout.data_access.WorkoutDraftDataAccessInterface;
import workout.entities.WorkoutDraft;

/**
 * Handles discarding the current workout draft.
 */
public class DiscardWorkoutDraftInteractor implements DiscardWorkoutDraftInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final DiscardWorkoutDraftOutputBoundary workoutPresenter;

    /**
     * Creates a DiscardWorkoutDraftInteractor with its required dependencies.
     *
     * @param workoutDraftDataAccess the data access object used to manage the draft
     * @param workoutPresenter the presenter that prepares the discard result view
     */
    public DiscardWorkoutDraftInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            DiscardWorkoutDraftOutputBoundary workoutPresenter) {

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
     * Discards the currently active workout draft.
     *
     * @param inputData the input data for discarding the workout draft
     */
    @Override
    public void execute(DiscardWorkoutDraftInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView("Discard input cannot be null.");
            return;
        }

        WorkoutDraft draft = workoutDraftDataAccess.getDraft();

        if (draft == null) {
            workoutPresenter.prepareFailView("No active workout draft exists.");
            return;
        }

        workoutDraftDataAccess.clearDraft();

        workoutPresenter.prepareSuccessView();
    }
}