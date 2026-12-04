package workout.use_cases.submit_workout_draft;

import workout.data_access.WorkoutDraftDataAccessInterface;
import workout.data_access.WorkoutHistoryDataAccessInterface;
import workout.entities.Workout;
import workout.entities.WorkoutDraft;

import java.util.Objects;

/**
 * Handles submitting an active workout draft to workout history.
 */
public class SubmitWorkoutDraftInteractor implements SubmitWorkoutDraftInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final WorkoutHistoryDataAccessInterface workoutHistoryDataAccess;
    private final SubmitWorkoutDraftOutputBoundary workoutPresenter;

    /**
     * Constructs a SubmitWorkoutDraftInteractor.
     *
     * @param workoutDraftDataAccess provides access to the active workout draft
     * @param workoutHistoryDataAccess provides access to workout history
     * @param workoutPresenter presents the result of submitting the draft
     */
    public SubmitWorkoutDraftInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            WorkoutHistoryDataAccessInterface workoutHistoryDataAccess,
            SubmitWorkoutDraftOutputBoundary workoutPresenter) {

        this.workoutDraftDataAccess = Objects.requireNonNull(workoutDraftDataAccess);
        this.workoutHistoryDataAccess = Objects.requireNonNull(workoutHistoryDataAccess);
        this.workoutPresenter = Objects.requireNonNull(workoutPresenter);
    }

    /**
     * Submits the active workout draft to workout history.
     *
     * @param inputData the input data required to submit the draft
     */
    @Override
    public void execute(SubmitWorkoutDraftInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView("Input data cannot be null.");
            return;
        }

        WorkoutDraft draft = workoutDraftDataAccess.getDraft();

        if (draft == null) {
            workoutPresenter.prepareFailView("There is no active workout draft to submit.");
            return;
        }

        Workout workout = draft.getWorkout();

        if (workout.getWorkoutExercises().isEmpty()) {
            workoutPresenter.prepareFailView(
                    "A workout must contain at least one exercise before it can be submitted.");
            return;
        }

        try {
            workoutHistoryDataAccess.saveWorkout(workout);
        } catch (RuntimeException exception) {
            workoutPresenter.prepareFailView(
                    "Unable to save workout to history: " + exception.getMessage());
            return;
        }

        workoutDraftDataAccess.clearDraft();

        workoutPresenter.prepareSuccessView(
                new SubmitWorkoutDraftOutputData(workout));
    }
}
