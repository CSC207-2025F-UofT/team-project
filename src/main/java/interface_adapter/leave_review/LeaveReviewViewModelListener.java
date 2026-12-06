package interface_adapter.leave_review;

/**
 * Listener notified when the leave review view model's state changes.
 * Implemented by the leave review panel.
 */
public interface LeaveReviewViewModelListener {
    /**
     * Called when the leave review state has changed, so the view can
     * update its display.
     */
    void stateChanged();
}
