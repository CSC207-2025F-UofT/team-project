package interface_adapter.Workout.Workout_Create_New;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.WorkoutDraftState;
import interface_adapter.Workout.WorkoutDraftViewModel;
import use_case.log_workout.create_workout.CreateWorkoutOutputBoundary;
import use_case.log_workout.create_workout.CreateWorkoutOutputData;

public class WorkoutCreateNewPresenter implements CreateWorkoutOutputBoundary {

    private final WorkoutDraftViewModel workoutDraftViewModel;
    private final MasterViewManager masterViewManager;

    public WorkoutCreateNewPresenter(WorkoutDraftViewModel workoutDraftViewModel, MasterViewManager masterViewManager) {
        this.workoutDraftViewModel = workoutDraftViewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(CreateWorkoutOutputData outputData) {
        final WorkoutDraftState state = workoutDraftViewModel.getState();
        state.setWorkoutDraft(outputData.getWorkoutDraft());
        workoutDraftViewModel.notifyStateChanged();

        masterViewManager.setState(WorkoutDraftViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String  message) {
        throw new RuntimeException(message);
    }
}
