package interface_adapter.Workout.Workout_Draft_Access;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.WorkoutDraftState;
import interface_adapter.Workout.WorkoutDraftViewModel;
import use_case.log_workout.get_workout.GetWorkoutOutputBoundary;
import use_case.log_workout.get_workout.GetWorkoutOutputData;


public class WorkoutDraftAccessPresenter implements GetWorkoutOutputBoundary {
    private final WorkoutDraftViewModel workoutDraftViewModel;
    private final MasterViewManager masterViewManager;

    public WorkoutDraftAccessPresenter(WorkoutDraftViewModel workoutDraftViewModel, MasterViewManager masterViewManager) {
        this.workoutDraftViewModel = workoutDraftViewModel;
        this.masterViewManager = masterViewManager;
    }
    @Override
    public void prepareSuccessView(GetWorkoutOutputData outputData) {
        // Update state of current routine and exercises
        final WorkoutDraftState state = workoutDraftViewModel.getState();
        state.setWorkoutDraft(outputData.getWorkoutDraftData());
       workoutDraftViewModel.notifyStateChanged();

        // Only navigate when entering the editor from another screen.
        if (!WorkoutDraftViewModel.VIEW_NAME.equals(masterViewManager.getCurrentViewName())) {
            masterViewManager.setState(workoutDraftViewModel.VIEW_NAME);
            masterViewManager.notifyViewChanged();
        }
    }

}
