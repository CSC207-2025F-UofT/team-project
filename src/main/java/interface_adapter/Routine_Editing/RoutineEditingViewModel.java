package interface_adapter.Routine_Editing;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for routine editing view
 */
public class RoutineEditingViewModel {

    public static final String VIEW_NAME = "routine editing";

    private final List<RoutineEditingViewModelListener> listeners = new ArrayList<>();

    private RoutineEditingState routineEditingState = new RoutineEditingState();

    public RoutineEditingState getState() {return this.routineEditingState;}

    public void setState(RoutineEditingState routineEditingState) {this.routineEditingState = routineEditingState;}

    public void addListener(RoutineEditingViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (RoutineEditingViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
