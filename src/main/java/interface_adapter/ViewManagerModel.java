package interface_adapter;


import java.util.ArrayList;
import java.util.List;

/**
 * Model for the View Manager. Its state is the name of the View which
 * is currently active. An initial state of "" is used.
 */
public class ViewManagerModel {

    private final List<ViewManagerModelListener> listeners = new ArrayList<>();

    private String currentViewName = "";

    /**
     * Returns the current view name
     */
    public String getCurrentViewName() {
        return this.currentViewName;
    }

    /**
     * Sets the current view state
     */
    public void setState(String currentViewName) {
        this.currentViewName = currentViewName;
    }

    /**
     * Adds a listener to the view manager model
     */
    public void addListener(ViewManagerModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies a change in view
     */
    public void notifyViewChanged() {
        for (ViewManagerModelListener listener : listeners) {
            listener.viewChanged();
        }
    }

}