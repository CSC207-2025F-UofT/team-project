package use_case.goal.create;

import entity.GoalType;
import use_case.routine.create.CreateRoutineOutputData;

public class CreateGoalOutputData {
    private final String id;
    private final String exerciseName;
    private final GoalType type;
    private final double targetRepsOrTime;
    private final double targetWeightOrPace;

    public CreateGoalOutputData(String id,
                                   String exerciseName,
                                   GoalType type,
                                   double targetRepsOrTime,
                                   double targetWeightOrPace) {
        this.id = id;
        this.exerciseName = exerciseName;
        this.type = type;
        this.targetRepsOrTime = targetRepsOrTime;
        this.targetWeightOrPace = targetWeightOrPace;
    }

    public String getId() { return id; }

    public String getExerciseName() { return exerciseName; }

    public GoalType getType() { return type; }

    public double getTargetRepsOrTime() { return targetRepsOrTime; }

    public double getTargetWeightOrPace() { return targetWeightOrPace; }
}
