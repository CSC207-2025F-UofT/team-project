package interface_adapter.Workout.Workout_Submit;

import java.util.ArrayList;
import java.util.List;

public class WorkoutAccessViewModel {

    public static final String COMPLETE_AT_LABEL = "Completed At:";

    private final List<WorkoutAccessViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "workout access";

    private WorkoutAccessState state = new WorkoutAccessState();

    public WorkoutAccessState getState() {return state;}

    public void setState(WorkoutAccessState state) {this.state = state;}

    public void addListener(WorkoutAccessViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (WorkoutAccessViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
