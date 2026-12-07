package use_case.routine.delete;

public class DeleteRoutineInputData {
    private final String routineName;

    public DeleteRoutineInputData(String routineName) {
        this.routineName = routineName;
    }

    public String getRoutineName() {
        return routineName;
    }
}
