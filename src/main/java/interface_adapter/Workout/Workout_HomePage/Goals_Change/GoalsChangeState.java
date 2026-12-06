package interface_adapter.Workout.Workout_HomePage.Goals_Change;

import use_case.goal.GoalData;

import java.util.List;

public class GoalsChangeState {
    private List<GoalData> goals;

    public List<GoalData> getGoals() {
        return goals;
    }

    public void setGoals(List<GoalData> goals) {
        this.goals = goals;
    }
}
