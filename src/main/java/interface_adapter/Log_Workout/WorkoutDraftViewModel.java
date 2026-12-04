package interface_adapter.Log_Workout;

import entity.WorkoutDraft;
import java.util.ArrayList;
import java.util.List;

public class WorkoutDraftViewModel {

    public static final String VIEW_NAME = "workout draft";

    private String errorMessage;
    private WorkoutDraft workoutDraft;

    private final List<WorkoutDraftViewModelListener> listeners =
            new ArrayList<>();

    public WorkoutDraft getWorkoutDraft() {
        return workoutDraft;
    }

    public void setWorkoutDraft(WorkoutDraft workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void addListener(WorkoutDraftViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (WorkoutDraftViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
