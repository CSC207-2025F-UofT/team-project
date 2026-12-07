package interface_adapter.Workout.Workout_Use_Routine;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.WorkoutDraftState;
import interface_adapter.Workout.WorkoutDraftViewModel;
import use_case.log_workout.use_routine.UseRoutineOutputBoundary;
import use_case.log_workout.use_routine.UseRoutineOutputData;

/**
 * Presents the results of the Use Routine use case.
 */
public class WorkoutUseRoutinePresenter implements UseRoutineOutputBoundary {

    private final WorkoutDraftViewModel workoutDraftViewModel;
    private final MasterViewManager masterViewManager;

    /**
     * Creates a UseRoutinePresenter with the required dependencies.
     *
     * @param masterViewManager the manager responsible for switching views
     * @param workoutDraftViewModel the view model for the workout draft
     */
    public WorkoutUseRoutinePresenter(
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
        final WorkoutDraftState state = workoutDraftViewModel.getState();
        state.setWorkoutDraft(outputData.getWorkoutDraft());
        state.setUncommittedRoutineExercises(outputData.getExercises());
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
        throw new RuntimeException(errorMessage);
    }
}
