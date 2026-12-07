package use_case.goal.get_single;

import use_case.goal.GoalData;

public class GetGoalOutputData {
    private final GoalData goal;

    public GetGoalOutputData(GoalData goal) {
        this.goal = goal;
    }

    public GoalData getGoal() { return goal; }
}
