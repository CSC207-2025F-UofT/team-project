package data_visualizer_app.interface_adapter.export;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Export feature.
 * Holds the current state and notifies listeners when the state changes.
 */

public class SaveDataViewModel {

    /** The list of listeners observing this view model. */
    private final List<SaveDataViewModelListener> listeners = new ArrayList<>();

    /** The unique name of the export view. */
    public static final String VIEW_NAME = "export data";

    /** The current state of the export view. */
    private SaveDataState state = new SaveDataState();

    /**
     * Gets the current state.
     *
     * @return the current state
     */
    public SaveDataState getState() {
        return this.state;
    }

    /**
     * Updates the state.
     *
     * @param state the new state
     */
    public void setState(SaveDataState state) {
        this.state = state;
    }

    /**
     * Adds a listener to be notified of state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(SaveDataViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the export is completed.
     */
    public void notifyExportCompleted() {
        for (SaveDataViewModelListener listener : listeners) {
            listener.exportCompleted();
        }
    }
}
