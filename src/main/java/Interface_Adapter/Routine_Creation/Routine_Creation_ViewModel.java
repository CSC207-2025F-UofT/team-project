package Interface_Adapter.Routine_Creation;

import java.util.ArrayList;
import java.util.List;
/**
 * The ViewModel for the Routine Creation View
 */
public class Routine_Creation_ViewModel {

    public static final String TITLE_INPUT_LABEL = "Title";

    public static final String SUBMIT_BUTTON_LABEL = "Submit";

    private final List<Routine_Creation_ViewModel_Listener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "routine creation";

    public void addListener(Routine_Creation_ViewModel_Listener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (Routine_Creation_ViewModel_Listener listener : listeners) {
            listener.stateChanged();
        }
    }

}
