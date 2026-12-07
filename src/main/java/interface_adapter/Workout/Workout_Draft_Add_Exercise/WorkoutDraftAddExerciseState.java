package interface_adapter.Workout.Workout_Draft_Add_Exercise;

public class WorkoutDraftAddExerciseState {
    private String exerciseName = "";
    private String exerciseDescription = "";
    private int sets = 0;
    private double repsOrDistance = 0.0;
    private double weightOrTime = 0.0;
    private String errorMessage;

    private String HEADER_LABEL = "New Exercise";

    private String REPS_OR_DISTANCE_LABEL = "Reps";

    private String WEIGHT_OR_TIME_LABEL = "Weight";

    public String getExerciseName() {return exerciseName;}

    public String getErrorMessage() {return errorMessage;}

    public String getExerciseDescription() {return exerciseDescription;}

    public int getSets() {return sets;}

    public double getRepsOrDistance() {return repsOrDistance;}

    public double getWeightOrTime() {return weightOrTime;}

    public String getRepsOrDistanceLabel() {return REPS_OR_DISTANCE_LABEL;}

    public String getWeightOrTimeLabel() {return WEIGHT_OR_TIME_LABEL;}

    public String getHeaderLabel() {return HEADER_LABEL;}

    public void setHEADER_LABEL(String HEADER_LABEL) {this.HEADER_LABEL = HEADER_LABEL;}

    public void setExerciseName(String exerciseName) {this.exerciseName = exerciseName;}

    public void setExerciseDescription(String exerciseDescription) {this.exerciseDescription = exerciseDescription;}

    public void setSets(int sets) {this.sets = sets;}

    public void setRepsOrDistance(double repsOrDistance) {this.repsOrDistance = repsOrDistance;}

    public void setWeightOrTime(double weightOrTime) {this.weightOrTime = weightOrTime;}

    public void setRepsOrDistance(String repsOrDistance) {
        if ("Distance".equalsIgnoreCase(repsOrDistance)) {
            this.REPS_OR_DISTANCE_LABEL = "Distance";
        } else {
            this.REPS_OR_DISTANCE_LABEL = "Reps";
        }
    }

    public void setWeightOrTime(String weightOrTime) {
        if ("Time".equalsIgnoreCase(weightOrTime)) {
            this.WEIGHT_OR_TIME_LABEL = "Time";
        } else {
            this.WEIGHT_OR_TIME_LABEL = "Weight";
        }
    }
    public void setErrorMessage(String errorMessage) {this.errorMessage = errorMessage;}
}
