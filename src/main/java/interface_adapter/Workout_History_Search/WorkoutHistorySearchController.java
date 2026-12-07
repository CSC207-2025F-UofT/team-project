package interface_adapter.Workout_History_Search;

import use_case.workout_history.WorkoutHistoryInputBoundary;
import use_case.workout_history.WorkoutHistoryInputData;

public class WorkoutHistorySearchController {

    private final WorkoutHistoryInputBoundary workoutHistoryInteractor;

    public WorkoutHistorySearchController( WorkoutHistoryInputBoundary workoutHistoryInteractor) {
        this.workoutHistoryInteractor = workoutHistoryInteractor;
    }
    public void execute(String searchParameter, boolean filterParameter) {
        workoutHistoryInteractor.execute(new WorkoutHistoryInputData(searchParameter, filterParameter));
    }
}
