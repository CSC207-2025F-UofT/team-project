package interface_adapter.Reviews;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the current Reviews state and notifies the registered listeners
 */
public class ReviewsViewModel {
    private List<ReviewsViewModelListener> listeners = new ArrayList<>();
    public static final String VIEW_NAME = "reviews";
    private ReviewsState state = new ReviewsState();

    /**
     * Returns the current view model state
     *
     * @return the current state object
     */
    public ReviewsState getState(){
        return this.state;
    }

    /**
     * Replaces the current view model states
     *
     * @param state the new view model state
     */
    public void setState(ReviewsState state){
        this.state = state;
    }

    /***
     * Registers a listener for view model state changes
     *
     * @param listener the listener to notify on state changes
     */
    public void addListener(ReviewsViewModelListener listener){
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view model state changed
     */
    public void notifyStateChanged(){
        for(ReviewsViewModelListener listener: listeners){
            listener.stateChanged();
        }
    }
}