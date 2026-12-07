package interface_adapter.Workout_History_Search;

import interface_adapter.MasterViewManager;
import use_case.workout_history.WorkoutHistoryOutputBoundary;
import use_case.workout_history.WorkoutHistoryOutputData;

public class WorkoutHistorySearchPresenter implements WorkoutHistoryOutputBoundary {

    private final WorkoutHistorySearchViewModel workoutHistoryViewModel;
    private final MasterViewManager masterViewManager;

    public WorkoutHistorySearchPresenter(WorkoutHistorySearchViewModel workoutHistoryViewModel, MasterViewManager masterViewManager) {
        this.workoutHistoryViewModel = workoutHistoryViewModel;
        this.masterViewManager = masterViewManager;
    }

    @Override
    public void prepareSuccessView(WorkoutHistoryOutputData outputData) {
        final WorkoutHistorySearchState state = workoutHistoryViewModel.getState();
        state.setHistory(outputData.getHistory());
        state.setErrorMessage(null);
        workoutHistoryViewModel.notifyStateChanged();
        // Searching on the history card should not trigger another navigation event.
        if (!WorkoutHistorySearchViewModel.VIEW_NAME.equals(masterViewManager.getCurrentViewName())) {
            masterViewManager.setState(WorkoutHistorySearchViewModel.VIEW_NAME);
            masterViewManager.notifyViewChanged();
        }
    }

    @Override
    public void prepareFailView(String message) {
        final WorkoutHistorySearchState state = workoutHistoryViewModel.getState();
        state.setErrorMessage(message);
        workoutHistoryViewModel.notifyStateChanged();
    }
}
