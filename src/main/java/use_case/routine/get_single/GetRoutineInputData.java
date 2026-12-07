package use_case.routine.get_single;

public class GetRoutineInputData {
    private final String routineName;

    public GetRoutineInputData (String routineName) {
        this.routineName = routineName;
    }

    public String getRoutineName() {
        return routineName;
    }
}
