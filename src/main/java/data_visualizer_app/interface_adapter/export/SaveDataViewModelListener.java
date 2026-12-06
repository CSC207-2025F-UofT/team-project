package data_visualizer_app.interface_adapter.export;

/**
 * Listener interface for the Export view model.
 * Notifies the UI when the export operation is completed.
 */
public interface SaveDataViewModelListener {

    /**
     * Called when the export operation finishes (either success or failure).
     */
    void exportCompleted();
}
