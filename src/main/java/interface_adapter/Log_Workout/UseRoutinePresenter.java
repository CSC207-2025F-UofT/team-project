package interface_adapter.Log_Workout;

import interface_adapter.MasterViewManager;
import use_case.log_workout.use_routine.UseRoutineOutputBoundary;
import use_case.log_workout.use_routine.UseRoutineOutputData;

public class UseRoutinePresenter implements UseRoutineOutputBoundary {

    private final WorkoutDraftViewModel workoutDraftViewModel;
    private final MasterViewManager masterViewManager;

    public UseRoutinePresenter(
            MasterViewManager masterViewManager,
            WorkoutDraftViewModel workoutDraftViewModel) {
        this.masterViewManager = masterViewManager;
        this.workoutDraftViewModel = workoutDraftViewModel;
    }

    @Override
    public void prepareSuccessView(UseRoutineOutputData outputData) {
        // TODO: workoutDraftViewModel should not save mutable properties, all mutables should be in state object that can be accessed by viewmodel
        workoutDraftViewModel.setWorkoutLogTime(outputData.getWorkoutLogTime());
        workoutDraftViewModel.setWorkoutExercises(outputData.getExercises());
        workoutDraftViewModel.setErrorMessage(null);
        workoutDraftViewModel.notifyStateChanged();

        masterViewManager.setState(WorkoutDraftViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        workoutDraftViewModel.setErrorMessage(errorMessage);
    }
}
