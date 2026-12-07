package interface_adapter.Workout.Workout_Draft_Delete_Exercise;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.WorkoutDraftViewModel;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseOutputBoundary;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseOutputData;


public class WorkoutDraftDeleteExercisePresenter implements WorkoutRemoveExerciseOutputBoundary {

    private final WorkoutDraftViewModel workoutDraftViewModel;
    private final MasterViewManager masterViewManager;

    public WorkoutDraftDeleteExercisePresenter(WorkoutDraftViewModel workoutDraftViewModel, MasterViewManager masterViewManager) {
        this.workoutDraftViewModel = workoutDraftViewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(WorkoutRemoveExerciseOutputData outputData) {
        masterViewManager.setState(workoutDraftViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        throw new RuntimeException(errorMessage);
    }

}
