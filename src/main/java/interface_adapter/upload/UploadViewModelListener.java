package interface_adapter.upload;

/**
 * A listener that is notified when the upload state changes.
 */
public interface UploadViewModelListener {

    /**
     * Called when the upload state was updated.
     */
    void stateChanged();
}
