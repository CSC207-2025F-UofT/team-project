package use_case.routine.get;

import use_case.routine.RoutineData;

import java.util.List;
import java.util.ArrayList;

public class GetRoutinesOutputData {
    private final List<RoutineData> routines;

    public GetRoutinesOutputData(List<RoutineData> routines) {
        this.routines = new ArrayList<>(routines);
    }

    public List<RoutineData> getRoutines() {
        return new ArrayList<>(routines);
    }
}
