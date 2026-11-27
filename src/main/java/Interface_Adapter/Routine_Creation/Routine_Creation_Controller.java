package Interface_Adapter.Routine_Creation;

import use_case.Routine.Routine_Creation_Input_Boundary;
import use_case.Routine.Routine_Creation_Input_Data;


/**
 * Controller for the routine creation use case.
 */
public class Routine_Creation_Controller {

    private final Routine_Creation_Input_Boundary routine_creation_interactor;

    public Routine_Creation_Controller(Routine_Creation_Input_Boundary routine_creation_interactor) {
        this.routine_creation_interactor = routine_creation_interactor;
    }

    /**
     * Executes the Routine Creation Use Case.
     * @param routine_name the new name of the routine
     */
    public void execute(String routine_name) {
        final Routine_Creation_Input_Data routine_creation_input_data = new Routine_Creation_Input_Data(routine_name);

        routine_creation_interactor.execute(routine_creation_input_data);
    }

}
