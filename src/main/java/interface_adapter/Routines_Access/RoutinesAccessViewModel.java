package interface_adapter.Routines_Access;


import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the Routine Access View
 */
public class RoutinesAccessViewModel {

    public static final String HEADING_LABEL = "My Routines";

    private final List<RoutinesAccessViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "routines access";

    private RoutinesAccessState state = new RoutinesAccessState();

    public RoutinesAccessState getState() {return state;}

    public void setState(RoutinesAccessState state) {this.state = state;}

    public void addListener(RoutinesAccessViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (RoutinesAccessViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
