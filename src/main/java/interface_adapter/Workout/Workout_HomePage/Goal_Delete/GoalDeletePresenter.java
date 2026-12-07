package interface_adapter.Workout.Workout_HomePage.Goal_Delete;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import use_case.goal.delete.DeleteGoalOutputBoundary;
import use_case.goal.delete.DeleteGoalOutputData;

public class GoalDeletePresenter implements DeleteGoalOutputBoundary {
    private final WorkoutHomepageViewModel workoutHomepageViewModel;
    private final MasterViewManager masterViewManager;

    public GoalDeletePresenter(WorkoutHomepageViewModel workoutHomepageViewModel, MasterViewManager masterViewManager) {
        this.workoutHomepageViewModel = workoutHomepageViewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(DeleteGoalOutputData outputData) {
        masterViewManager.setState(workoutHomepageViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        throw new RuntimeException(errorMessage);
    }

}
