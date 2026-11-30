package interface_adapter.Routine_Add_Exercise;

public class RoutineAddExerciseState {
    private String routineName = "";
    private String errorMessage;
    private String routineID = "";

    public String getRoutineName() {return routineName;}

    public String getErrorMessage() {return errorMessage;}

    public String getRoutineID() {return routineID;}

    public void setRoutineName(String routineName) {this.routineName = routineName;}
    public void setErrorMessage(String errorMessage) {this.errorMessage = errorMessage;}
    public void setRoutineID(String routineID) {this.routineID = routineID;}
}
