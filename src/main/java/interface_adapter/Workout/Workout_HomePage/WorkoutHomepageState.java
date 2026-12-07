package interface_adapter.Workout.Workout_HomePage;

import use_case.goal.GoalData;

import java.util.List;

/**
 * State of the workout homepage
 */
public class WorkoutHomepageState {

    private List<GoalData> goals;

    private Boolean unfinishedWorkout;

    public List<GoalData> getGoals() {
        return goals;
    }

    public void setGoals(List<GoalData> goals) {
        this.goals = goals;
    }

    public Boolean getUnfinishedWorkout() {
        return unfinishedWorkout;
    }

    public void setUnfinishedWorkout(Boolean unfinishedWorkout) {
        this.unfinishedWorkout = unfinishedWorkout;
    }
}
