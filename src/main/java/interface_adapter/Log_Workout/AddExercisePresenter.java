package interface_adapter.Log_Workout;

import use_case.log_workout.add_exercise.AddExerciseOutputBoundary;
import use_case.log_workout.add_exercise.AddExerciseOutputData;

/**
 * Presents the results of the Add Exercise use case.
 */
public class AddExercisePresenter implements AddExerciseOutputBoundary {

    private final WorkoutDraftViewModel workoutDraftViewModel;

    /**
     * Creates an AddExercisePresenter with its required ViewModel.
     *
     * @param workoutDraftViewModel the ViewModel for the workout draft view
     */
    public AddExercisePresenter(WorkoutDraftViewModel workoutDraftViewModel) {
        this.workoutDraftViewModel = workoutDraftViewModel;
    }

    /**
     * Updates the view with the modified workout draft.
     *
     * @param outputData the output data containing the updated workout draft
     */
    @Override
    public void prepareSuccessView(AddExerciseOutputData outputData) {
        workoutDraftViewModel.setWorkoutDraft(outputData.getWorkoutDraft());
        workoutDraftViewModel.setErrorMessage(null);
        workoutDraftViewModel.notifyStateChanged();
    }

    /**
     * Updates the view with an error message.
     *
     * @param errorMessage the explanation of why the exercise could not be added
     */
    @Override
    public void prepareFailView(String errorMessage) {
        workoutDraftViewModel.setErrorMessage(errorMessage);
        workoutDraftViewModel.notifyStateChanged();
    }
}