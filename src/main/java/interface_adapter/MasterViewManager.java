package interface_adapter;
import java.util.ArrayList;
import java.util.List;

/**
 * Model for the Master View Manager. Its state is the name of the View which
 * is currently active. An initial state of "home" is used.
 */
public class MasterViewManager {

    private final List<MasterViewListener> listeners = new ArrayList<>();

    private String currentViewName = "";

    public String getCurrentViewName() {
        return this.currentViewName;
    }

    public void setState(String currentViewName) {
        this.currentViewName = currentViewName;
    }

    public void addListener(MasterViewListener listener) {
        listeners.add(listener);
    }

    public void notifyViewChanged() {
        for (MasterViewListener listener : listeners) {
            listener.viewChanged();
        }
    }


}
