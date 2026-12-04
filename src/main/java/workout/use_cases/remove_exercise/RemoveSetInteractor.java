package workout.use_cases.remove_exercise;

import workout.data_access.WorkoutDraftDataAccessInterface;
import workout.entities.WorkoutDraft;
import workout.entities.WorkoutExercise;

import java.util.List;
import java.util.Objects;

/**
 * Handles removing a set from a workout exercise in the active workout draft.
 */
public class RemoveSetInteractor implements RemoveSetInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final RemoveSetOutputBoundary workoutPresenter;

    /**
     * Constructs a RemoveSetInteractor.
     *
     * @param workoutDraftDataAccess provides access to the active workout draft
     * @param workoutPresenter presents the result of removing the set
     */
    public RemoveSetInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            RemoveSetOutputBoundary workoutPresenter) {

        this.workoutDraftDataAccess = Objects.requireNonNull(workoutDraftDataAccess);
        this.workoutPresenter = Objects.requireNonNull(workoutPresenter);
    }

    /**
     * Removes a set from the specified workout exercise in the active draft.
     *
     * @param inputData the input data required to remove the set
     */
    @Override
    public void execute(RemoveSetInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView("Input data cannot be null.");
            return;
        }

        WorkoutDraft draft = workoutDraftDataAccess.getDraft();

        if (draft == null) {
            workoutPresenter.prepareFailView("There is no active workout draft.");
            return;
        }

        List<WorkoutExercise> workoutExercises =
                draft.getWorkout().getWorkoutExercises();

        int exerciseIndex = inputData.getWorkoutExerciseIndex();

        if (exerciseIndex < 0 || exerciseIndex >= workoutExercises.size()) {
            workoutPresenter.prepareFailView("Invalid workout exercise index.");
            return;
        }

        WorkoutExercise workoutExercise = workoutExercises.get(exerciseIndex);

        int setIndex = inputData.getSetIndex();

        if (setIndex < 0 || setIndex >= workoutExercise.getSets().size()) {
            workoutPresenter.prepareFailView("Invalid set index.");
            return;
        }

        workoutExercise.removeSet(setIndex);

        try {
            workoutDraftDataAccess.saveDraft(draft);
        } catch (RuntimeException exception) {
            workoutPresenter.prepareFailView(
                    "Unable to save workout draft: " + exception.getMessage());
            return;
        }

        workoutPresenter.prepareSuccessView(new RemoveSetOutputData(draft));
    }
}
