package interface_adapter.Workout.Workout_HomePage.Goal_Access;

import use_case.goal.GoalData;

public class GoalAccessState {
    private GoalData goalData;

    public GoalData getGoalData() {
        return goalData;
    }

    public void setGoalData(GoalData goalData) {
        this.goalData = goalData;
    }

}
