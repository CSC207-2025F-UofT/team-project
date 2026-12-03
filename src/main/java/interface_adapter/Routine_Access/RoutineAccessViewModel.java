package interface_adapter.Routine_Access;


import interface_adapter.Routine_Access.RoutineAccessState;
import interface_adapter.Routine_Access.RoutineAccessViewModelListener;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the Routine Access View
 */
public class RoutineAccessViewModel {

    public static final String HEADING_LABEL = "My Routines";

    private final List<RoutineAccessViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "routine access";

    private RoutineAccessState state = new RoutineAccessState();

    public RoutineAccessState getState() {return state;}

    public void setState(RoutineAccessState state) {this.state = state;}

    public void addListener(RoutineAccessViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (RoutineAccessViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
