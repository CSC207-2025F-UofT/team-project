package interface_adapter.edit_review;

import java.util.ArrayList;
import java.util.List;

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

        public void addListener(EditReviewViewModelListener listener) {
            listeners.add(listener);
        }

        public String getViewName() {
            return VIEW_NAME;
        }

        public void notifyStateChanged() {
            for (EditReviewViewModelListener listener : listeners) {
                listener.stateChanged();
            }
        }
}
