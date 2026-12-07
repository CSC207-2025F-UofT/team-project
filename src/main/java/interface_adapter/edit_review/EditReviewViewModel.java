package interface_adapter.edit_review;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the edit review use case.
 * Holds the current state set by the presenter and notifies its listeners
 * (the edit review panel) when the state changes.
 */
public class EditReviewViewModel {
    
    private final List<EditReviewViewModelListener> listeners = new ArrayList<>();
    
    public static final String VIEW_NAME = "edit review";
    
    private EditReviewState state = new EditReviewState();
    
    public EditReviewState getState() {
        return this.state;
    }
        
    public void setState(EditReviewState state) {
        this.state = state;
    }
    
    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(EditReviewViewModelListener listener) {
        listeners.add(listener);
    }

    public String getViewName() {
        return VIEW_NAME;
    }

    /**
     * Notifies all listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (EditReviewViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
