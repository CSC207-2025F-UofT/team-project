package interface_adapter.Workout.Workout_Draft_Add_Exercise;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.WorkoutDraftViewModel;
import use_case.log_workout.add_exercise.AddExerciseOutputBoundary;
import use_case.log_workout.add_exercise.AddExerciseOutputData;

/**
 * Presents the results of the Add Exercise use case.
 */
public class WorkoutDraftAddExercisePresenter implements AddExerciseOutputBoundary {

    private final WorkoutDraftViewModel workoutDraftViewModel;
    private final MasterViewManager masterViewManager;
    private final WorkoutDraftAddExerciseViewModel workoutDraftAddExerciseViewModel;

    /**
     * Creates an AddExercisePresenter with its required ViewModel.
     *
     * @param workoutDraftViewModel the ViewModel for the workout draft view
     */
    public WorkoutDraftAddExercisePresenter(WorkoutDraftViewModel workoutDraftViewModel, MasterViewManager masterViewManager,
                                            WorkoutDraftAddExerciseViewModel workoutDraftAddExerciseViewModel) {
        this.workoutDraftViewModel = workoutDraftViewModel;
        this.masterViewManager = masterViewManager;
        this.workoutDraftAddExerciseViewModel = workoutDraftAddExerciseViewModel;
    }

    /**
     * Updates the view with the modified workout draft.
     *
     * @param outputData the output data containing the updated workout draft
     */
    @Override
    public void prepareSuccessView(AddExerciseOutputData outputData) {
        masterViewManager.setState(workoutDraftViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    /**
     * Updates the view with an error message.
     *
     * @param errorMessage the explanation of why the exercise could not be added
     */
    @Override
    public void prepareFailView(String errorMessage) {
        final WorkoutDraftAddExerciseState state = workoutDraftAddExerciseViewModel.getState();
        state.setErrorMessage(errorMessage);
        workoutDraftAddExerciseViewModel.notifyStateChanged();
    }
}