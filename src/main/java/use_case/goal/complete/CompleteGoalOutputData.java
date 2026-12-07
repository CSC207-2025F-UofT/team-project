package use_case.goal.complete;

import use_case.goal.GoalData;

import java.time.LocalDateTime;

public class CompleteGoalOutputData {
    private final String goalId;
    private final boolean completed;
    private final LocalDateTime completedAt;
    private final GoalData goalData;

    public CompleteGoalOutputData(String goalId, boolean completed, LocalDateTime completedAt,  GoalData goalData) {
        this.goalId = goalId;
        this.completed = completed;
        this.completedAt = completedAt;
        this.goalData = goalData;
    }

    public String getGoalId() { return goalId; }

    public boolean isCompleted() { return completed; }

    public LocalDateTime getCompletedAt() { return completedAt; }

    public GoalData getGoalData() { return goalData; }
}
