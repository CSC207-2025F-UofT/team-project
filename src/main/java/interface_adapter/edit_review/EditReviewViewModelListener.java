package interface_adapter.edit_review;

/**
 * Listener notified when the edit review view model's state changes.
 * Implemented by the edit review panel.
 */
public interface EditReviewViewModelListener {
    /**
     * Called when the edit review state has changed, so the view can
     * update its display.
     */
    void stateChanged();
}
