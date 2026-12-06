package use_case.goal.delete;

public class DeleteGoalInputData {
    private final String goalId;

    public DeleteGoalInputData(String goalId) {
        this.goalId = goalId;
    }

    public String getGoalId() {
        return goalId;
    }
}
