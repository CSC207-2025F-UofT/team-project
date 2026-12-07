package interface_adapter.Routine_Creation;

public class RoutineCreationState {
    private String routineName = "";
    private String errorMessage;

    public String getRoutineName() {return this.routineName;}

    public String getErrorMessage() {return this.errorMessage;}

    public void setRoutineName(String routineName) {this.routineName = routineName;}

    public void setErrorMessage(String errorMessage) {this.errorMessage = errorMessage;}
}
