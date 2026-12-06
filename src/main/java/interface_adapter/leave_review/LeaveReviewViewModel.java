package interface_adapter.leave_review;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the leave review use case.
 * Holds the current state set by the presenter and notifies its listeners
 * (the leave review panel) when the state changes.
 */
public class LeaveReviewViewModel {
    
    private final List<LeaveReviewViewModelListener> listeners = new ArrayList<>();
    
    public static final String VIEW_NAME = "leave review";
    
    private LeaveReviewState state = new LeaveReviewState();
    
    public LeaveReviewState getState() {
        return this.state;
    }

    public void setState(LeaveReviewState state) {
        this.state = state;
    }
    
    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(LeaveReviewViewModelListener listener) {
        listeners.add(listener);
    }

    public String getViewName() {
        return VIEW_NAME;
    }
        
    /**
     * Notifies all listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (LeaveReviewViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
