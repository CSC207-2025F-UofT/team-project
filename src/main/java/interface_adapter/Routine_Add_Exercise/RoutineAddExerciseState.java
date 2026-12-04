package interface_adapter.Routine_Add_Exercise;

public class RoutineAddExerciseState {
    private String exerciseName = "";
    private String exerciseDescription = "";
    private int sets = 0;
    private double repsOrTime = 0.0;
    private double weightOrPace = 0.0;
    private String errorMessage;

    private String REPS_OR_TIME_LABEL = "Reps";

    private String WEIGHT_OR_PACE_LABEL = "Weight";

    public String getExerciseName() {return exerciseName;}

    public String getErrorMessage() {return errorMessage;}

    public String getExerciseDescription() {return exerciseDescription;}

    public int getSets() {return sets;}

    public double getRepsOrTime() {return repsOrTime;}

    public double getWeightOrPace() {return weightOrPace;}

    public String getRepsOrTimeLabel() {return REPS_OR_TIME_LABEL;}

    public String getWeightOrPaceLabel() {return WEIGHT_OR_PACE_LABEL;}

    public void setExerciseName(String exerciseName) {this.exerciseName = exerciseName;}

    public void setExerciseDescription(String exerciseDescription) {this.exerciseDescription = exerciseDescription;}

    public void setSets(int sets) {this.sets = sets;}

    public void setRepsOrTime(double repsOrTime) {this.repsOrTime = repsOrTime;}

    public void setWeightOrPace(double weightOrPace) {this.weightOrPace = weightOrPace;}

    public void setRepsOrTime(String repsOrTime) {
        if (repsOrTime.toLowerCase().contains("t")) {
            this.REPS_OR_TIME_LABEL = "Time";
        } else {
            this.REPS_OR_TIME_LABEL = "Reps";
        }
    }

    public void setWeightOrPace(String weightOrPace) {
        if (weightOrPace.toLowerCase().contains("p")) {
            this.WEIGHT_OR_PACE_LABEL = "Pace";
        } else {
            this.WEIGHT_OR_PACE_LABEL = "Weight";
        }
    }
    public void setErrorMessage(String errorMessage) {this.errorMessage = errorMessage;}
}
