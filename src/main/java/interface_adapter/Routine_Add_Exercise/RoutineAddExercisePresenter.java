package interface_adapter.Routine_Add_Exercise;

import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Editing.RoutineEditingViewModel;
import use_case.routine.add_exercise.RoutineAddExerciseOutputBoundary;
import use_case.routine.add_exercise.RoutineAddExerciseOutputData;

public class RoutineAddExercisePresenter implements RoutineAddExerciseOutputBoundary {

    private final RoutineAddExerciseViewModel routineAddExerciseViewModel;
    private final MasterViewManager masterViewManager;
    private final RoutineEditingViewModel routineEditingViewModel;

    public RoutineAddExercisePresenter(RoutineAddExerciseViewModel routineAddExerciseViewModel,
                                       MasterViewManager masterViewManager,
                                       RoutineEditingViewModel routineEditingViewModel) {
        this.routineAddExerciseViewModel = routineAddExerciseViewModel;
        this.masterViewManager = masterViewManager;
        this.routineEditingViewModel = routineEditingViewModel;
    }

    @Override
    public void prepareSuccessView(RoutineAddExerciseOutputData routineAddExerciseOutputData) {
        // Switch back to routine editing view via master
        // so editing view will auto update exercise list.
        masterViewManager.setState(routineEditingViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String message) {
        final RoutineAddExerciseState state = routineAddExerciseViewModel.getState();
        state.setErrorMessage(message);
        routineAddExerciseViewModel.notifyStateChanged();
    }
}
