package interface_adapter.Workout.Workout_HomePage.Goal_Access;

import interface_adapter.MasterViewManager;
import use_case.goal.get.GetGoalsOutputData;
import use_case.goal.get_single.GetGoalOutputBoundary;
import use_case.goal.get_single.GetGoalOutputData;

public class GoalAccessPresenter implements GetGoalOutputBoundary {

    private final GoalAccessViewModel viewModel;

    private final MasterViewManager masterViewManager;

    public GoalAccessPresenter(GoalAccessViewModel viewModel, MasterViewManager masterViewManager) {
        this.viewModel = viewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(GetGoalOutputData outputData) {
        final GoalAccessState state = viewModel.getState();
        state.setGoalData(outputData.getGoal());
        masterViewManager.setState(viewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.notifyStateChanged();
    }


}
