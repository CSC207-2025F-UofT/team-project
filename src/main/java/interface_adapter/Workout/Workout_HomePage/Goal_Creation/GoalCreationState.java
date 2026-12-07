package interface_adapter.Workout.Workout_HomePage.Goal_Creation;

import entity.GoalType;

public class GoalCreationState {
    private String exerciseName;

    private String goalType;

    private double targetRepsOrDistance;

    public String TARGET_REP_OR_DISTANCE_LABEL = "Reps";

    private double targetWeightOrTime;

    public String TARGET_WEIGHT_OR_TIME_LABEL = "Weight";

    private String errorMessage;

    public String getRoutineName() {return this.exerciseName;}

    public String getGoalType() {return this.goalType;}

    public double getTargetRepsOrDistance() {return this.targetRepsOrDistance;}

    public double getTargetWeightOrTime() {return this.targetWeightOrTime;}

    public String getErrorMessage() {return this.errorMessage;}

    public void setRoutineName(String routineName) {this.exerciseName = routineName;}

    public void setGoalType(GoalType goalType) {
        if (goalType == GoalType.STRENGTH) {
            this.goalType = "Strength";
            this.TARGET_REP_OR_DISTANCE_LABEL = "Reps";
            this.TARGET_WEIGHT_OR_TIME_LABEL = "Weight";
        } else {
            this.goalType = "Running";
            this.TARGET_REP_OR_DISTANCE_LABEL = "Distance";
            this.TARGET_WEIGHT_OR_TIME_LABEL = "Time";
        }
    }

    public void  setTargetRepsOrDistance(double targetRepsOrDistance) {
        this.targetRepsOrDistance = targetRepsOrDistance;
    }

    public void setTargetWeightOrTime(double targetWeightOrTime) {
        this.targetWeightOrTime = targetWeightOrTime;
    }

    public void setErrorMessage(String errorMessage) {this.errorMessage = errorMessage;}
}
