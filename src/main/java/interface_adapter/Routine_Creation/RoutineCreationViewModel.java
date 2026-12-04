package interface_adapter.Routine_Creation;

import java.util.ArrayList;
import java.util.List;
import interface_adapter.Routine_Creation.RoutineCreationState;
/**
 * The ViewModel for the Routine Creation View
 */
public class RoutineCreationViewModel {

    public static final String TITLE_INPUT_LABEL = "Title";

    public static final String SUBMIT_BUTTON_LABEL = "Submit";

    public static final String CANCEL_BUTTON_LABEL = "cancel";

    private final List<RoutineCreationViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "routine creation";

    private RoutineCreationState state = new RoutineCreationState();

    public RoutineCreationState getState() {return state;}

    public void setState(RoutineCreationState state) {this.state = state;}

    public void addListener(RoutineCreationViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (RoutineCreationViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
