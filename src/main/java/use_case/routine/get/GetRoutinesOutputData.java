package use_case.routine.get;

import java.util.List;
import java.util.ArrayList;

public class GetRoutinesOutputData {
    private final List<RoutineData> routines;

    public GetRoutinesOutputData(List<RoutineData> routines) {
        this.routines = new ArrayList<>(routines);
    }

    public List<String> getRoutines() {
        List<String> routineNames = new ArrayList<String>();

        for (RoutineData routine : routines) {
            routineNames.add(routine.getName());
        }
        return routineNames;
    }
}
