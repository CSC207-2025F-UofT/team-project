package interface_adapter.Workout.Workout_Submit;

import interface_adapter.MasterViewManager;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftInputData;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftOutputBoundary;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftOutputData;

public class WorkoutSubmitPresenter implements SubmitWorkoutDraftOutputBoundary {

    WorkoutAccessViewModel workoutAccessViewModel;
    MasterViewManager masterViewManager;

    public WorkoutSubmitPresenter(WorkoutAccessViewModel workoutAccessViewModel,  MasterViewManager masterViewManager) {
        this.workoutAccessViewModel = workoutAccessViewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(SubmitWorkoutDraftOutputData outputData) {
        final WorkoutAccessState state = workoutAccessViewModel.getState();
        state.setWorkoutData(outputData.getWorkoutData());
        workoutAccessViewModel.notifyStateChanged();
        masterViewManager.setState(workoutAccessViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        throw new RuntimeException(errorMessage);
    }

}
