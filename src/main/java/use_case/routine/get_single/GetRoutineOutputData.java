package use_case.routine.get_single;

import use_case.routine.RoutineData;

public class GetRoutineOutputData {
    private final RoutineData routine;

    public GetRoutineOutputData(RoutineData routine) {
        this.routine = routine;
    }

    public RoutineData getRoutine() {
        return routine;
    }
}
