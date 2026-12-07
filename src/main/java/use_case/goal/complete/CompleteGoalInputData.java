package use_case.goal.complete;

public class CompleteGoalInputData {
    private final String goalId;

    public CompleteGoalInputData(String goalId) {
        this.goalId = goalId;
    }

    public String getGoalId() { return goalId; }
}
