package entity;

import java.time.LocalDateTime;

public class Goal {
    private final String id;
    private final String exerciseName;
    private final GoalType type;
    private final double targetRepsOrTime;
    private final double targetWeightOrPace;

    private boolean completed;
    private LocalDateTime completedAt;

    public Goal(String id,
                String exerciseName,
                GoalType type,
                double targetRepsOrTime,
                double targetWeightOrPace) {
        this(id, exerciseName, type, targetRepsOrTime, targetWeightOrPace, false, null);
    }
    public Goal(String id,
                String exerciseName,
                GoalType type,
                double targetRepsOrTime,
                double targetWeightOrPace,
                boolean completed,
                LocalDateTime completedAt) {

        validateAll(id, exerciseName, type, targetRepsOrTime, targetWeightOrPace, completed, completedAt);

        this.id = id;
        this.exerciseName = exerciseName;
        this.type = type;
        this.targetRepsOrTime = targetRepsOrTime;
        this.targetWeightOrPace = targetWeightOrPace;
        this.completed = completed;
        this.completedAt = completedAt;
    }

    public String getId() {
        return id;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public GoalType getType() {
        return type;
    }

    public double getTargetRepsOrTime() {
        return targetRepsOrTime;
    }

    public double getTargetWeightOrPace() {
        return targetWeightOrPace;
    }

    public boolean isCompleted() {
        return completed;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void markCompleted() {
        if (!completed) {
            completed = true;
            completedAt = LocalDateTime.now();
        }
    }

    private static void validateAll(String id,
                                    String exerciseName,
                                    GoalType type,
                                    double targetRepsOrTime,
                                    double targetWeightOrPace,
                                    boolean completed,
                                    LocalDateTime completedAt) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Goal ID cannot be blank.");
        }
        if (exerciseName == null || exerciseName.isBlank()) {
            throw new IllegalArgumentException("Exercise cannot be blank.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Goal type cannot be null.");
        }
        if (!Double.isFinite(targetRepsOrTime) || targetRepsOrTime <= 0) {
            throw new IllegalArgumentException("Target reps/time must be positive.");
        }
        if (!Double.isFinite(targetWeightOrPace) || targetWeightOrPace < 0) {
            throw new IllegalArgumentException("Target weight/pace cannot be negative.");
        }
        if (type == GoalType.RUNNING && targetWeightOrPace == 0) {
            throw new IllegalArgumentException(
                    "Running pace must be positive."
            );
        }
        if (completed && completedAt == null) {
            throw new IllegalArgumentException(
                    "Completed goals must have a completion date."
            );
        }
        if (!completed && completedAt != null) {
            throw new IllegalArgumentException(
                    "Incomplete goals cannot have a completion date."
            );
        }
    }
}
