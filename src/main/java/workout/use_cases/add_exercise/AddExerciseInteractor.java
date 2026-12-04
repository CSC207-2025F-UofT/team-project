package workout.use_cases.add_exercise;

import workout.data_access.WorkoutDraftDataAccessInterface;
import workout.entities.WorkoutDraft;
import workout.entities.WorkoutExercise;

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

        if (inputData.getExercise() == null) {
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

        WorkoutExercise workoutExercise =
                new WorkoutExercise(inputData.getExercise());

        draft.getWorkout().addWorkoutExercise(workoutExercise);

        workoutDraftDataAccess.saveDraft(draft);

        AddExerciseOutputData outputData =
                new AddExerciseOutputData(draft);

        workoutPresenter.prepareSuccessView(outputData);
    }
}
