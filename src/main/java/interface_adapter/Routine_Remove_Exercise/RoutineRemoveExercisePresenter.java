package interface_adapter.Routine_Remove_Exercise;

import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Access.RoutineAccessViewModel;
import use_case.routine.remove_exercise.RoutineRemoveExerciseOutputBoundary;
import use_case.routine.remove_exercise.RoutineRemoveExerciseOutputData;

public final class RoutineRemoveExercisePresenter implements RoutineRemoveExerciseOutputBoundary {
    private final MasterViewManager manager;
    public RoutineRemoveExercisePresenter(MasterViewManager manager) { this.manager = manager; }
    @Override public void prepareSuccessView(RoutineRemoveExerciseOutputData outputData) {
        manager.setState(RoutineAccessViewModel.VIEW_NAME);
        manager.notifyViewChanged();
    }
    @Override public void prepareFailView(String message) { throw new IllegalStateException(message); }
}

