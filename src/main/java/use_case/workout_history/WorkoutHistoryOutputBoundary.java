package use_case.workout_history;

public interface WorkoutHistoryOutputBoundary {
    void displayHistory(WorkoutHistoryOutputData outputData);
    void displayError(String errorMessage);
}
