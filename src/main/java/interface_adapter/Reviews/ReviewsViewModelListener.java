package interface_adapter.Reviews;

/**
 * Receives notifications when the Reviews view model changes
 */
public interface ReviewsViewModelListener {
    /**
     * Handles the notification that the Reviews view model state changed.
     */
    void stateChanged();
}
