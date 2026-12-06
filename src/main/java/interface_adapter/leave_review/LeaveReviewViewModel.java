package interface_adapter.leave_review;

import java.util.ArrayList;
import java.util.List;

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

        public void addListener(LeaveReviewViewModelListener listener) {
            listeners.add(listener);
        }

        public String getViewName() {
            return VIEW_NAME;
        }

        public void notifyStateChanged() {
            for (LeaveReviewViewModelListener listener : listeners) {
                listener.stateChanged();
            }
        }
}
