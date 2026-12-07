package use_case.goal.create;

import entity.GoalType;

public class CreateGoalInputData {
    private final String exerciseName;
    private final GoalType type;
    private final double targetRepsOrTime;
    private final double targetWeightOrPace;

    public CreateGoalInputData(String exerciseName,
                               GoalType type,
                               double targetRepsOrTime,
                               double targetWeightOrPace) {
        this.exerciseName = exerciseName;
        this.type = type;
        this.targetRepsOrTime = targetRepsOrTime;
        this.targetWeightOrPace = targetWeightOrPace;
    }

    public String getExerciseName() { return exerciseName; }

    public GoalType getType() { return type; }

    public double getTargetRepsOrTime() { return targetRepsOrTime; }

    public double getTargetWeightOrPace() { return targetWeightOrPace; }
}
