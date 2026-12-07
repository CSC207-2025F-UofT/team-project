package interface_adapter.Detail;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * The ViewModel for the Movie Detail View.
 */
public class DetailViewModel {

    /** The view name identifier for the movie detail view. */
    public static final String VIEW_NAME = "movie detail";

    /** The current state object for movie details. */
    private DetailState state = new DetailState();

    /** Property change support for notifying view listeners. */
    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    /**
     * Returns the current detail state.
     *
     * @return the current detail state
     */
    public DetailState getState() {
        return state;
    }

    /**
     * Sets the current detail state.
     *
     * @param newState the new detail state to set
     */
    public void setState(final DetailState newState) {
        this.state = newState;
    }

    /**
     * Notifies registered listeners that the detail state has changed.
     */
    public void notifyStateChanged() {
        support.firePropertyChange("state", null, this.state);
    }

    /**
     * Adds a property change listener to this ViewModel.
     *
     * @param listener the property change listener to add
     */
    public void addPropertyChangeListener(
            final PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
