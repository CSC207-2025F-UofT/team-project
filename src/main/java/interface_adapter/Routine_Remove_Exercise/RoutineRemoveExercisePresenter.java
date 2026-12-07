package interface_adapter.Routine_Remove_Exercise;

import interface_adapter.MasterViewManager;
import interface_adapter.Exercise_Access.ExerciseAccessViewModel;
import interface_adapter.Routine_Editing.RoutineEditingViewModel;
import java.util.Objects;
import interface_adapter.Routine_Access.RoutineAccessViewModel;
import use_case.routine.remove_exercise.RoutineRemoveExerciseOutputBoundary;
import use_case.routine.remove_exercise.RoutineRemoveExerciseOutputData;

public final class RoutineRemoveExercisePresenter implements RoutineRemoveExerciseOutputBoundary {
    private final MasterViewManager manager;
    private final ExerciseAccessViewModel exerciseAccessViewModel;

    public RoutineRemoveExercisePresenter(MasterViewManager manager,
                                          ExerciseAccessViewModel exerciseAccessViewModel) {
        this.manager = Objects.requireNonNull(manager);
        this.exerciseAccessViewModel = Objects.requireNonNull(exerciseAccessViewModel);
    }
    @Override public void prepareSuccessView(RoutineRemoveExerciseOutputData outputData) {
        // Return to the originating routine screen only after successful removal.
        String caller = exerciseAccessViewModel.getState().getViewCaller();
        String destination = RoutineAccessViewModel.VIEW_NAME;
        if (ExerciseAccessViewModel.VIEW_NAME.equals(manager.getCurrentViewName())
                && RoutineEditingViewModel.VIEW_NAME.equals(caller)) {
            destination = RoutineEditingViewModel.VIEW_NAME;
        }
        manager.setState(destination);
        manager.notifyViewChanged();
    }
    @Override public void prepareFailView(String message) { throw new IllegalStateException(message); }
}

