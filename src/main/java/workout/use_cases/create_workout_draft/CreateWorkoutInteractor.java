package workout.use_cases.create_workout_draft;

import workout.data_access.WorkoutDraftDataAccessInterface;
import workout.entities.Workout;
import workout.entities.WorkoutDraft;

import java.time.LocalDateTime;

/**
 * Handles the creation of a new workout.
 */
public class CreateWorkoutInteractor implements CreateWorkoutInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final CreateWorkoutOutputBoundary workoutPresenter;

    /**
     * Creates a CreateWorkoutInteractor with the given dependencies.
     *
     * @param workoutDraftDataAccess the data access interface for workout drafts
     * @param workoutPresenter the output boundary for presenting the result
     */
    public CreateWorkoutInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            CreateWorkoutOutputBoundary workoutPresenter) {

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
     * Creates a new workout draft or restores the existing draft.
     *
     * @param inputData the input data containing the workout date and time
     */
    @Override
    public void execute(CreateWorkoutInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView(
                    "Workout input data cannot be null.");
            return;
        }

        WorkoutDraft existingDraft = workoutDraftDataAccess.getDraft();

        if (existingDraft != null) {
            CreateWorkoutOutputData outputData =
                    new CreateWorkoutOutputData(existingDraft);

            workoutPresenter.prepareSuccessView(outputData);
            return;
        }

        LocalDateTime dateTime = inputData.getDateTime();

        if (dateTime == null) {
            workoutPresenter.prepareFailView(
                    "Workout date and time cannot be null.");
            return;
        }

        Workout workout = new Workout(dateTime);
        WorkoutDraft draft = new WorkoutDraft(workout, true, null);

        workoutDraftDataAccess.saveDraft(draft);

        CreateWorkoutOutputData outputData =
                new CreateWorkoutOutputData(draft);

        workoutPresenter.prepareSuccessView(outputData);
    }
}