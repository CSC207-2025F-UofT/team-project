package interface_adapter.Routines_Delete_Routine;

import interface_adapter.MasterViewManager;
import interface_adapter.Routines_Access.RoutinesAccessViewModel;
import use_case.routine.delete.DeleteRoutineOutputBoundary;
import use_case.routine.delete.DeleteRoutineOutputData;

public class RoutinesDeleteRoutinePresenter implements DeleteRoutineOutputBoundary {

    private final RoutinesAccessViewModel routinesAccessViewModel;
    private final MasterViewManager masterViewManager;

    public RoutinesDeleteRoutinePresenter(RoutinesAccessViewModel routinesAccessViewModel, MasterViewManager masterViewManager) {
        this.routinesAccessViewModel = routinesAccessViewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(DeleteRoutineOutputData outputData) {
        masterViewManager.setState(routinesAccessViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        throw new RuntimeException(errorMessage);
    }
}
