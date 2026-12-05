package interface_adapter.Log_Workout;

import interface_adapter.MasterViewManager;
import use_case.log_workout.use_routine.UseRoutineOutputBoundary;
import use_case.log_workout.use_routine.UseRoutineOutputData;

/**
 * Presents the results of the Use Routine use case.
 */
public class UseRoutinePresenter implements UseRoutineOutputBoundary {

    private final WorkoutDraftViewModel workoutDraftViewModel;
    private final MasterViewManager masterViewManager;

    /**
     * Creates a UseRoutinePresenter with the required dependencies.
     *
     * @param masterViewManager the manager responsible for switching views
     * @param workoutDraftViewModel the view model for the workout draft
     */
    public UseRoutinePresenter(
            MasterViewManager masterViewManager,
            WorkoutDraftViewModel workoutDraftViewModel) {
        this.masterViewManager = masterViewManager;
        this.workoutDraftViewModel = workoutDraftViewModel;
    }

    /**
     * Updates the workout draft view model and navigates to the workout draft view.
     *
     * @param outputData the output data containing the workout draft
     */
    @Override
    public void prepareSuccessView(UseRoutineOutputData outputData) {
        // TODO: workoutDraftViewModel should not save mutable properties, all mutables should be in state object that can be accessed by viewmodel
        workoutDraftViewModel.setWorkoutLogTime(outputData.getWorkoutLogTime());
        workoutDraftViewModel.setExercises(outputData.getExercises());
        workoutDraftViewModel.setErrorMessage(null);
        workoutDraftViewModel.notifyStateChanged();

        masterViewManager.setState(WorkoutDraftViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    /**
     * Displays an error message in the workout draft view model.
     *
     * @param errorMessage the error message to display
     */
    @Override
    public void prepareFailView(String errorMessage) {
        workoutDraftViewModel.setErrorMessage(errorMessage);
    }
}
