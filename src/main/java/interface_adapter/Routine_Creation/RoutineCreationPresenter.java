package interface_adapter.Routine_Creation;

import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Editing.RoutineEditingState;
import interface_adapter.Routine_Editing.RoutineEditingViewModel;
import use_case.routine.create.CreateRoutineOutputBoundary;
import use_case.routine.create.CreateRoutineOutputData;

/**
 * The Presenter for the Routine Creation use case.
 */
public class RoutineCreationPresenter implements CreateRoutineOutputBoundary {

    private final RoutineCreationViewModel routineCreationViewModel;
    private final MasterViewManager masterViewManager;
    private final RoutineEditingViewModel routineEditingViewModel;

    public RoutineCreationPresenter(MasterViewManager masterViewManager,
                          RoutineCreationViewModel routineCreationViewModel,
                                    RoutineEditingViewModel routineEditingViewModel) {
        this.masterViewManager = masterViewManager;
        this.routineCreationViewModel = routineCreationViewModel;
        this.routineEditingViewModel = routineEditingViewModel;
    }

    /**
     *
     * @param response that contains routine.id and routine.name are passed to routine editing view.
     */
    @Override
    public void prepareSuccessView(CreateRoutineOutputData response) {
        // On success, switch to the routine add exercise view.
        RoutineEditingState routineEditingState = new RoutineEditingState();
        routineEditingState.setCurrentRoutineName(response.getName());
        routineEditingViewModel.setState(routineEditingState);
        routineEditingViewModel.notifyStateChanged();

        routineCreationViewModel.setState(
                new RoutineCreationState()
        );

        masterViewManager.setState(routineEditingViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final RoutineCreationState state = routineCreationViewModel.getState();
        state.setErrorMessage(error);
        routineCreationViewModel.notifyStateChanged();
    }
}
