package interface_adapter.Workout.Workout_HomePage.Goals_Access;

import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageState;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import interface_adapter.Workout.Workout_HomePage.Goals_Change.GoalsChangeViewModel;
import use_case.goal.get.GetGoalsOutputBoundary;
import use_case.goal.get.GetGoalsOutputData;

public class GoalsAccessPresenter implements GetGoalsOutputBoundary {

    private final WorkoutHomepageViewModel workoutHomepageViewModel;

    private final GoalsChangeViewModel goalsChangeViewModel;

    public GoalsAccessPresenter(WorkoutHomepageViewModel workoutHomepageViewModel) {
        this(workoutHomepageViewModel, null);
    }

    public GoalsAccessPresenter(WorkoutHomepageViewModel workoutHomepageViewModel,
                                GoalsChangeViewModel goalsChangeViewModel) {
        this.workoutHomepageViewModel = workoutHomepageViewModel;
        this.goalsChangeViewModel = goalsChangeViewModel;
    }

    @Override
    public void prepareSuccessView(GetGoalsOutputData getGoalsOutputData) {
        final WorkoutHomepageState state = workoutHomepageViewModel.getWorkoutHomepageState();

        state.setGoals(getGoalsOutputData.getGoals());
        if (goalsChangeViewModel != null) {
            goalsChangeViewModel.getState().setGoals(getGoalsOutputData.getGoals());
            goalsChangeViewModel.notifyStateChanged();
        }
        workoutHomepageViewModel.notifyStateChanged();
    }
}
