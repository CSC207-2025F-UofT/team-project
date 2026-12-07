package interface_adapter.Routines_Access;

import use_case.routine.get.GetRoutinesInputBoundary;


/**
 * Controller for the routines access use case.
 */
public class RoutinesAccessController {

    private final GetRoutinesInputBoundary getRoutinesInteractor;

    public RoutinesAccessController(GetRoutinesInputBoundary getRoutinesInteractor) {
        this.getRoutinesInteractor = getRoutinesInteractor;
    }
    /**
     * Executes the Get Routines Use Case.
     */
    public void execute() {
        getRoutinesInteractor.execute();
    }

}
