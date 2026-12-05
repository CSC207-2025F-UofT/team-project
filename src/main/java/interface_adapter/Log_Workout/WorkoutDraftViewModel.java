package interface_adapter.Log_Workout;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class WorkoutDraftViewModel {

    public static final String VIEW_NAME = "workout draft";

    private String errorMessage;
    private LocalDateTime workoutLogTime;
    private List<String> exercises;

    private final List<WorkoutDraftViewModelListener> listeners =
            new ArrayList<>();

    public LocalDateTime getWorkoutLogTime() {
        return workoutLogTime;
    }

    public void setWorkoutLogTime(LocalDateTime workoutLogTime) {
        this.workoutLogTime = workoutLogTime; 
    }

    public List<String> getExercises() {
        return exercises;
    }

    public void setExercises(List<String> exercises) {
        this.exercises = exercises;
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
