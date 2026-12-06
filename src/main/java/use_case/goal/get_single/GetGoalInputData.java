package use_case.goal.get_single;

public class GetGoalInputData {
    private final String goalId;

    public GetGoalInputData(String goalId) {
        this.goalId = goalId;
    }

    public String getGoalId() { return goalId; }
}
