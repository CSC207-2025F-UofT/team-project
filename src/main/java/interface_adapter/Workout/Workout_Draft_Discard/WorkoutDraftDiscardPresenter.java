package interface_adapter.Workout.Workout_Draft_Discard;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.WorkoutDraftState;
import interface_adapter.Workout.WorkoutDraftViewModel;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import use_case.log_workout.discard_workout.DiscardWorkoutDraftOutputBoundary;

import java.util.List;

public class WorkoutDraftDiscardPresenter implements DiscardWorkoutDraftOutputBoundary {

    private final MasterViewManager masterViewManager;
    private final WorkoutHomepageViewModel viewModel;
    private final WorkoutDraftViewModel workoutDraftViewModel;

    public WorkoutDraftDiscardPresenter(MasterViewManager masterViewManager, WorkoutHomepageViewModel viewModel,  WorkoutDraftViewModel workoutDraftViewModel) {
        this.masterViewManager = masterViewManager;
        this.viewModel = viewModel;
        this.workoutDraftViewModel = workoutDraftViewModel;
    }

    @Override
    public void prepareSuccessView() {
        final WorkoutDraftState state =  workoutDraftViewModel.getState();
        state.setUncommittedRoutineExercises(List.of());
        workoutDraftViewModel.notifyStateChanged();
        masterViewManager.setState(viewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String message) {
        masterViewManager.setState(viewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }
}
