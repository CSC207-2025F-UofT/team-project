package interface_adapter.Routine_Access;

import use_case.routine.get.GetRoutinesInputBoundary;


/**
 * Controller for the routines access use case.
 */
public class RoutineAccessController {

    private final GetRoutinesInputBoundary getRoutinesInteractor;

    public RoutineAccessController(GetRoutinesInputBoundary getRoutinesInteractor) {
        this.getRoutinesInteractor = getRoutinesInteractor;
    }
    /**
     * Executes the Get Routines Use Case.
     */
    public void execute() {
        getRoutinesInteractor.execute();
    }

}
