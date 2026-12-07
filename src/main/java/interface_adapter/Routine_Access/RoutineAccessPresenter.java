package interface_adapter.Routine_Access;

import interface_adapter.MasterViewManager;
import use_case.routine.get_single.GetRoutineOutputBoundary;
import use_case.routine.get_single.GetRoutineOutputData;

/** Uses the existing Get Routine use case, but targets the access card. */
public final class RoutineAccessPresenter implements GetRoutineOutputBoundary {
    private final RoutineAccessViewModel viewModel;
    private final MasterViewManager manager;
    public RoutineAccessPresenter(RoutineAccessViewModel viewModel, MasterViewManager manager) {
        this.viewModel = viewModel;
        this.manager = manager;
    }
    @Override public void prepareSuccessView(GetRoutineOutputData outputData) {
        RoutineAccessState state = new RoutineAccessState();
        state.setRoutineId(outputData.getRoutine().getId());
        state.setRoutineName(outputData.getRoutine().getName());
        state.setExercises(outputData.getRoutine().getExercises());
        viewModel.setState(state);
        viewModel.notifyStateChanged();
        if (!RoutineAccessViewModel.VIEW_NAME.equals(manager.getCurrentViewName())) {
            manager.setState(RoutineAccessViewModel.VIEW_NAME);
            manager.notifyViewChanged();
        }
    }
    // Also supports a failure callback if the current boundary defines it.
    @Override
    public void prepareFailView(String message) { throw new IllegalStateException(message); }
}

