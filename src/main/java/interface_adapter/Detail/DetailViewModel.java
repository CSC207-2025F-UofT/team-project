package interface_adapter.Detail;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * The ViewModel for the Movie Detail View.
 */
public class DetailViewModel {
    public static final String VIEW_NAME = "movie detail";

    private DetailState state = new DetailState();
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    public DetailState getState() {
        return state;
    }

    public void setState(DetailState state) {
        this.state = state;
    }

    public void notifyStateChanged() {
        support.firePropertyChange("state", null, this.state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}