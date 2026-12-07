package interface_adapter.Routines_Access;

import use_case.routine.RoutineData;

import java.util.List;

public class RoutinesAccessState {

    private List<RoutineData> routines;

    public List<RoutineData> getRoutines() {return this.routines;}

    public void setRoutines(List<RoutineData> routines) {this.routines = routines;}
}
