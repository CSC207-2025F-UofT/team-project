package interface_adapter.dashboard;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the dashboard's state and tells listening views when it changes
 * (Observer pattern). Both the Current Quest and History pages listen to
 * this one view model, so they always agree with each other.
 */
public class DashboardViewModel {

    /** Name of the property fired when the state changes. */
    public static final String STATE_PROPERTY = "state";

    /** Name the view manager can use for this view. */
    public static final String VIEW_NAME = "dashboard";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private DashboardState state = new DashboardState();

    public DashboardState getState() {
        return state;
    }

    /**
     * Replaces the current state. Call {@link #firePropertyChanged()} afterwards.
     *
     * @param state the new state
     */
    public void setState(DashboardState state) {
        this.state = state;
    }

    /** Tells every listener that the state changed. */
    public void firePropertyChanged() {
        support.firePropertyChange(STATE_PROPERTY, null, state);
    }

    /**
     * Registers a view to be told about state changes.
     *
     * @param listener the view
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
