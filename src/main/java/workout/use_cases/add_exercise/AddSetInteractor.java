package workout.use_cases.add_exercise;

import workout.data_access.WorkoutDraftDataAccessInterface;
import workout.entities.WorkoutDraft;
import workout.entities.WorkoutExercise;

import java.util.List;
import java.util.Objects;

/**
 * Handles adding a set to a workout exercise in the active workout draft.
 */
public class AddSetInteractor implements AddSetInputBoundary {

    private final WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private final AddSetOutputBoundary workoutPresenter;

    /**
     * Constructs an AddSetInteractor.
     *
     * @param workoutDraftDataAccess provides access to the active workout draft
     * @param workoutPresenter presents the result of adding a set
     */
    public AddSetInteractor(
            WorkoutDraftDataAccessInterface workoutDraftDataAccess,
            AddSetOutputBoundary workoutPresenter) {

        this.workoutDraftDataAccess = Objects.requireNonNull(workoutDraftDataAccess);
        this.workoutPresenter = Objects.requireNonNull(workoutPresenter);
    }

    /**
     * Adds a set to the specified workout exercise in the active draft.
     *
     * @param inputData the input data required to add the set
     */
    @Override
    public void execute(AddSetInputData inputData) {

        if (inputData == null) {
            workoutPresenter.prepareFailView("Input data cannot be null.");
            return;
        }

        if (inputData.getExerciseSet() == null) {
            workoutPresenter.prepareFailView("Exercise set cannot be null.");
            return;
        }

        WorkoutDraft draft = workoutDraftDataAccess.getDraft();

        if (draft == null) {
            workoutPresenter.prepareFailView("There is no active workout draft.");
            return;
        }

        List<WorkoutExercise> workoutExercises =
                draft.getWorkout().getWorkoutExercises();

        int index = inputData.getWorkoutExerciseIndex();

        if (index < 0 || index >= workoutExercises.size()) {
            workoutPresenter.prepareFailView("Invalid workout exercise index.");
            return;
        }

        WorkoutExercise workoutExercise = workoutExercises.get(index);

        workoutExercise.addSet(inputData.getExerciseSet());

        try {
            workoutDraftDataAccess.saveDraft(draft);
        } catch (RuntimeException exception) {
            workoutPresenter.prepareFailView(
                    "Unable to save workout draft: " + exception.getMessage());
            return;
        }

        workoutPresenter.prepareSuccessView(new AddSetOutputData(draft));
    }
}
