package interface_adapter.update_application_status;

/** Listens for changes to the update application view model's state. */
public interface UpdateApplicationViewModelListener {
    /** Called when the update application state was updated. */
    void stateChanged();
}
