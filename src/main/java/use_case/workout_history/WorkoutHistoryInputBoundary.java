package use_case.workout_history;

public interface WorkoutHistoryInputBoundary {
    void requestHistory(WorkoutHistoryInputData inputData);
    void modifyHistory(WorkoutHistoryInputData inputData);
}
