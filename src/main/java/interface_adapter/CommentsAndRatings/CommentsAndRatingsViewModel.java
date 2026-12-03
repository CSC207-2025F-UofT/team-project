package interface_adapter.CommentsAndRatings;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the current CommentsAndRatings state and notifies the registered listeners
 */
public class CommentsAndRatingsViewModel {
    private List<CommentsAndRatingsViewModelListener> listeners = new ArrayList<>();
    public static final String VIEW_NAME = "reviews";
    private CommentsAndRatingsState state = new CommentsAndRatingsState();

    /**
     * Returns the current view model state
     *
     * @return the current state object
     */
    public CommentsAndRatingsState getState(){
        return this.state;
    }

    /**
     * Replaces the current view model states
     *
     * @param state the new view model state
     */
    public void setState(CommentsAndRatingsState state){
        this.state = state;
    }

    /***
     * Registers a listener for view model state changes
     *
     * @param listener the listener to notify on state changes
     */
    public void addListener(CommentsAndRatingsViewModelListener listener){
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view model state changed
     */
    public void notifyStateChanged(){
        for(CommentsAndRatingsViewModelListener listener: listeners){
            listener.stateChanged();
        }
    }
}