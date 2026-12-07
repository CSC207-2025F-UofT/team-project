package interface_adapter.Workout.Workout_HomePage;

import use_case.goal.get.GetGoalsOutputBoundary;
import use_case.goal.get.GetGoalsOutputData;

/**
 * Presenter for the workout homepage
 */
public class WorkoutHomepagePresenter implements GetGoalsOutputBoundary {

    private final WorkoutHomepageViewModel workoutHomepageViewModel;

    public WorkoutHomepagePresenter(WorkoutHomepageViewModel workoutHomepageViewModel) {
        this.workoutHomepageViewModel = workoutHomepageViewModel;
    }

    @Override
    public void prepareSuccessView(GetGoalsOutputData getGoalsOutputData) {
        final WorkoutHomepageState state = workoutHomepageViewModel.getWorkoutHomepageState();

        state.setGoals(getGoalsOutputData.getGoals());

        workoutHomepageViewModel.notifyStateChanged();
    }
}
