package Interface_Adapter.Routine_Creation;

import Interface_Adapter.Master_View_Manager;
import Interface_Adapter.Routine_Creation.Routine_Creation_ViewModel;
import use_case.Routine.Routine_Creation_Output_Boundary;
import use_case.Routine.Routine_Creation_Output_Data;

/**
 * The Presenter for the Routine Creation use case.
 */
public class Routine_Creation_Presenter implements Routine_Creation_Output_Boundary {

    private final Routine_Creation_ViewModel routine_creation_viewModel;
    private final Master_View_Manager master_view_manager;

    public Routine_Creation_Presenter(Master_View_Manager master_view_manager,
                          Routine_Creation_ViewModel routine_creation_viewModel) {
        this.master_view_manager = master_view_manager;
        this.routine_creation_viewModel = routine_creation_viewModel;
    }

    @Override
    public void prepareSuccessView(Routine_Creation_Output_Data response) {
        // On success, switch to the routine add exercise view.
        master_view_manager.request_view("Add Exercise to Routine");
    }

    @Override
    public void prepareFailView(String error) {
        master_view_manager.report_error(error);
    }
}
