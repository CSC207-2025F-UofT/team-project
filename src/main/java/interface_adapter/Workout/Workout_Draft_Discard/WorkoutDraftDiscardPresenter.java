package interface_adapter.Workout.Workout_Draft_Discard;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import use_case.log_workout.discard_workout.DiscardWorkoutDraftOutputBoundary;

public class WorkoutDraftDiscardPresenter implements DiscardWorkoutDraftOutputBoundary {

    private final MasterViewManager masterViewManager;
    private final WorkoutHomepageViewModel viewModel;

    public WorkoutDraftDiscardPresenter(MasterViewManager masterViewManager, WorkoutHomepageViewModel viewModel) {
        this.masterViewManager = masterViewManager;
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        masterViewManager.setState(viewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String message) {
        masterViewManager.setState(viewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }
}
