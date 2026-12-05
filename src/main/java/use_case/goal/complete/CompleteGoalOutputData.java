package use_case.goal.complete;

import java.time.LocalDateTime;

public class CompleteGoalOutputData {
    private final String goalId;
    private final boolean completed;
    private final LocalDateTime completedAt;

    public CompleteGoalOutputData(String goalId, boolean completed, LocalDateTime completedAt) {
        this.goalId = goalId;
        this.completed = completed;
        this.completedAt = completedAt;
    }

    public String getGoalId() { return goalId; }

    public boolean isCompleted() { return completed; }

    public LocalDateTime getCompletedAt() { return completedAt; }
}
