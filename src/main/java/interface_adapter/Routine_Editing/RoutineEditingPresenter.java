package interface_adapter.Routine_Editing;

import interface_adapter.MasterViewManager;
import use_case.routine.get.GetRoutinesOutputData;
import use_case.routine.get_single.GetRoutineOutputBoundary;
import use_case.routine.get_single.GetRoutineOutputData;

public class RoutineEditingPresenter implements GetRoutineOutputBoundary {

    private final RoutineEditingViewModel routineEditingViewModel;
    private final MasterViewManager masterViewManager;

    public RoutineEditingPresenter(RoutineEditingViewModel routineEditingViewModel,  MasterViewManager masterViewManager) {
        this.routineEditingViewModel = routineEditingViewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(GetRoutineOutputData getRoutineOutputData) {
        // Update state of current routine and exercises
        final RoutineEditingState state = routineEditingViewModel.getState();
        state.setCurrentRoutineName(getRoutineOutputData.getRoutine().getName());
        state.setExercises(getRoutineOutputData.getRoutine().getExercises());
        routineEditingViewModel.notifyStateChanged();

        // Only navigate when entering the editor from another screen.
        if (!RoutineEditingViewModel.VIEW_NAME.equals(masterViewManager.getCurrentViewName())) {
            masterViewManager.setState(RoutineEditingViewModel.VIEW_NAME);
            masterViewManager.notifyViewChanged();
        }
    }

    @Override
    public void prepareFailView(String errorMessage) {
        throw new RuntimeException(errorMessage);
    }
}
