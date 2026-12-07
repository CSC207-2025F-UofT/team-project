package interface_adapter.Workout.Workout_HomePage.Goal_Creation;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import use_case.goal.create.CreateGoalOutputBoundary;
import use_case.goal.create.CreateGoalOutputData;

public class GoalCreationPresenter implements CreateGoalOutputBoundary {

    private final WorkoutHomepageViewModel workoutHomepageViewModel;
    private final MasterViewManager masterViewManager;
    private final GoalCreationViewModel goalCreationViewModel;

    public GoalCreationPresenter(WorkoutHomepageViewModel workoutHomepageViewModel, MasterViewManager masterViewManager,  GoalCreationViewModel goalCreationViewModel) {
        this.workoutHomepageViewModel = workoutHomepageViewModel;
        this.masterViewManager = masterViewManager;
        this.goalCreationViewModel = goalCreationViewModel;
    }

    @Override
    public void prepareSuccessView(CreateGoalOutputData outputData) {
        masterViewManager.setState(workoutHomepageViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String message) {
        final GoalCreationState state = goalCreationViewModel.getState();
        state.setErrorMessage(message);
        goalCreationViewModel.notifyStateChanged();
    }
}
