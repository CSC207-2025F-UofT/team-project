package use_case.goal.get;

import use_case.goal.GoalData;

import java.util.ArrayList;
import java.util.List;

public class GetGoalsOutputData {
    private final List<GoalData> goals;

    public GetGoalsOutputData(List<GoalData> goals) {
        this.goals = new ArrayList<>(goals);
    }

    public List<GoalData> getGoals() {
        return new ArrayList<>(goals);
    }
}
