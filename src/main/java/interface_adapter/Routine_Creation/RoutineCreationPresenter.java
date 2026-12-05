package interface_adapter.Routine_Creation;

import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModel;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseState;
import use_case.routine.create.CreateRoutineOutputBoundary;
import use_case.routine.create.CreateRoutineOutputData;

/**
 * The Presenter for the Routine Creation use case.
 */
public class RoutineCreationPresenter implements CreateRoutineOutputBoundary {

    private final RoutineCreationViewModel routineCreationViewModel;
    private final MasterViewManager masterViewManager;
    private final RoutineAddExerciseViewModel routineAddExerciseViewModel;

    public RoutineCreationPresenter(MasterViewManager masterViewManager,
                          RoutineCreationViewModel routineCreationViewModel,
                                    RoutineAddExerciseViewModel routineAddExerciseViewModel) {
        this.masterViewManager = masterViewManager;
        this.routineCreationViewModel = routineCreationViewModel;
        this.routineAddExerciseViewModel = routineAddExerciseViewModel;
    }

    /**
     *
     * @param response that contains routine.id and routine.name are passed to routine editing view.
     */
    @Override
    public void prepareSuccessView(CreateRoutineOutputData response) {
        // On success, switch to the routine add exercise view.
        RoutineAddExerciseState routineAddExerciseState = new RoutineAddExerciseState();
        routineAddExerciseState.setRoutineID(response.getId());
        routineAddExerciseState.setRoutineName(response.getName());
        routineAddExerciseViewModel.setState(routineAddExerciseState);
        routineAddExerciseViewModel.notifyStateChanged();

        routineCreationViewModel.setState(
                new RoutineCreationState()
        );

        masterViewManager.setState(routineAddExerciseViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final RoutineCreationState state = routineCreationViewModel.getState();
        state.setErrorMessage(error);
        routineCreationViewModel.notifyStateChanged();
    }
}
