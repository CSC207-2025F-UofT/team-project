package interface_adapter.Workout.Workout_HomePage.Goal_Complete;

import use_case.goal.GoalData;

import java.time.LocalDateTime;

public class GoalCompleteState {
    private GoalData goalData;

    private LocalDateTime completedAt;

    public GoalData getGoalData() { return goalData; }

    public void setGoalData(GoalData goalData) { this.goalData = goalData; }

    public LocalDateTime getCompletedAt() { return completedAt; }

    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}
