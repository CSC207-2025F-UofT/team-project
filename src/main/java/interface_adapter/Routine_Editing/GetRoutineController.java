package interface_adapter.Routine_Editing;

import use_case.routine.get_single.GetRoutineInputBoundary;
import use_case.routine.get_single.GetRoutineInputData;

public class GetRoutineController {

    private final GetRoutineInputBoundary getRoutineInteractor;

    public GetRoutineController(GetRoutineInputBoundary getRoutineInteractor) {
        this.getRoutineInteractor = getRoutineInteractor;
    }

    public void execute(String routineName) {
        final GetRoutineInputData inputData = new GetRoutineInputData(routineName);

        getRoutineInteractor.execute(inputData);
    }
}
