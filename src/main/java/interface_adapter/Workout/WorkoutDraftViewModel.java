package interface_adapter.Workout;

import use_case.log_workout.WorkoutDraftData;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores immutable values of the workout draft view and a getter for the state and notifies its listeners
 * when the state changes.
 */
public class WorkoutDraftViewModel {

    public static final String VIEW_NAME = "workout draft";

    private final List<WorkoutDraftViewModelListener> listeners = new ArrayList<>();

    private WorkoutDraftState state = new WorkoutDraftState();

    public WorkoutDraftState getState() {
        return state;
    }

    public void setState(WorkoutDraftState state) {
        this.state = state;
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