package interface_adapter.Routines_Delete_Routine;

import use_case.routine.delete.DeleteRoutineInputBoundary;
import use_case.routine.delete.DeleteRoutineInputData;

public class RoutinesDeleteRoutineController {

    private final DeleteRoutineInputBoundary deleteRoutineInteractor;

    public RoutinesDeleteRoutineController(DeleteRoutineInputBoundary deleteRoutineInteractor) {
        this.deleteRoutineInteractor = deleteRoutineInteractor;
    }

    public void execute(String routineName) {
        deleteRoutineInteractor.execute(new DeleteRoutineInputData(routineName));
    }
}
