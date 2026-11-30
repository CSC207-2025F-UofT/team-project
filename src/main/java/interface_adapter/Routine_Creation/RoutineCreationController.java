package interface_adapter.Routine_Creation;

import use_case.routine.create.CreateRoutineInputBoundary;
import use_case.routine.create.CreateRoutineInputData;


/**
 * Controller for the routine creation use case.
 */
public class RoutineCreationController {

    private final CreateRoutineInputBoundary routineCreationInteractor;

    public RoutineCreationController(CreateRoutineInputBoundary routineCreationInteractor) {
        this.routineCreationInteractor = routineCreationInteractor;
    }

    /**
     * Executes the Routine Creation Use Case.
     * @param routineName the new name of the routine
     */
    public void execute(String routineName) {
        final CreateRoutineInputData routineCreationInputData = new CreateRoutineInputData(routineName);

        routineCreationInteractor.execute(routineCreationInputData);
    }

}
