package interface_adapter.Log_Workout;

import use_case.log_workout.WorkoutDraftData;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores immutable values of the workout draft view and a getter for the state and notifies its listeners
 * when the state changes.
 */
public class WorkoutDraftViewModel {

    public static final String VIEW_NAME = "workout draft";

    private String errorMessage;
    private WorkoutDraftData workoutDraft;
    private List<String> exerciseSearchResults = new ArrayList<>();

    private final List<WorkoutDraftViewModelListener> listeners = new ArrayList<>();

    /**
     * Returns the current workout draft data.
     *
     * @return the current workout draft
     */
    public WorkoutDraftData getWorkoutDraft() {
        return workoutDraft;
    }

    /**
     * Sets the current workout draft data.
     *
     * @param workoutDraft the workout draft to store
     */
    public void setWorkoutDraft(WorkoutDraftData workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    /**
     * Returns the matching exercise names from the latest search.
     *
     * @return a copy of the matching exercise names
     */
    public List<String> getExerciseSearchResults() {
        return new ArrayList<>(exerciseSearchResults);
    }

    /**
     * Sets the matching exercise names from an exercise search.
     *
     * @param exerciseSearchResults the matching exercise names
     */
    public void setExerciseSearchResults(List<String> exerciseSearchResults) {
        this.exerciseSearchResults = new ArrayList<>(exerciseSearchResults);
    }

    /**
     * Returns the current error message.
     *
     * @return the error message, or null if there is no error
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message for the view.
     *
     * @param errorMessage the error message to display
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Registers a listener to be notified when the view state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(WorkoutDraftViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view state has changed.
     */
    public void notifyStateChanged() {
        for (WorkoutDraftViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}