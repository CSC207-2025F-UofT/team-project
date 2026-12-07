package interface_adapter.Workout_History_Search;

import use_case.workout_history.WorkoutEntry;

import java.util.List;

public class WorkoutHistorySearchState {

    private List<WorkoutEntry> history;

    private String errorMessage;

    public List<WorkoutEntry> getHistory() {
        return history;
    }

    public void setHistory(List<WorkoutEntry> history) {
        this.history = history;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

}
