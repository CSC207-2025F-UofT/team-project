package use_case.goal;

import entity.GoalType;

import java.time.LocalDateTime;

public class GoalData {
    private final String id;
    private final String exerciseName;
    private final GoalType type;
    private final double targetRepsOrTime;
    private final double targetWeightOrPace;
    private final boolean completed;
    private final LocalDateTime completedAt;

    public GoalData(String id,
                    String exerciseName,
                    GoalType type,
                    double targetRepsOrTime,
                    double targetWeightOrPace,
                    boolean completed,
                    LocalDateTime completedAt) {
        this.id = id;
        this.exerciseName = exerciseName;
        this.type = type;
        this.targetRepsOrTime = targetRepsOrTime;
        this.targetWeightOrPace = targetWeightOrPace;
        this.completed = completed;
        this.completedAt = completedAt;
    }

    public String getId() { return id; }

    public String getExerciseName() { return exerciseName; }

    public GoalType getType() { return type; }

    public double getTargetRepsOrTime() { return targetRepsOrTime; }

    public double getTargetWeightOrPace() { return targetWeightOrPace; }

    public boolean isCompleted() { return completed; }

    public LocalDateTime getCompletedAt() { return completedAt; }
}
