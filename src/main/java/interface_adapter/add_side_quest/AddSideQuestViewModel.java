package interface_adapter.add_side_quest;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the Add Side Quest screen's state and lets the view know whenever it changes.
 */
public class AddSideQuestViewModel {
    /** The property name that gets fired when the state changes. */
    public static final String STATE_PROPERTY = "state";
    /** The name the add side quest page goes by when switching pages. */
    public static final String VIEW_NAME = "add side quest";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private AddSideQuestState state = new AddSideQuestState();

    /**
     * Gets the current state.
     *
     * @return the state
     */
    public AddSideQuestState getState() {
        return state;
    }

    /**
     * Swaps in a new state. Remember to call firePropertyChanged after.
     *
     * @param state the new state
     */
    public void setState(AddSideQuestState state) {
        this.state = state;
    }

    /** Tells everyone listening that the state changed. */
    public void firePropertyChanged() {
        support.firePropertyChange(STATE_PROPERTY, null, state);
    }

    /**
     * Adds a listener for state changes, which is usually the view.
     *
     * @param listener the listener
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
