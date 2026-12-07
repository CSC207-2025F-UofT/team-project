package interface_adapter.Workout.Workout_HomePage.Goal_Complete;

import interface_adapter.MasterViewManager;
import use_case.goal.complete.CompleteGoalOutputBoundary;
import use_case.goal.complete.CompleteGoalOutputData;

public class GoalCompletePresenter implements CompleteGoalOutputBoundary {

    private final GoalCompleteViewModel viewModel;
    private final MasterViewManager masterViewManager;
    public GoalCompletePresenter(GoalCompleteViewModel viewModel, MasterViewManager masterViewManager) {
        this.viewModel = viewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(CompleteGoalOutputData outputData) {
        final GoalCompleteState state = viewModel.getState();
        state.setGoalData(outputData.getGoalData());
        state.setCompletedAt(outputData.getCompletedAt());
        viewModel.notifyStateChanged();
        masterViewManager.setState(viewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        throw new RuntimeException(errorMessage);
    }

}
