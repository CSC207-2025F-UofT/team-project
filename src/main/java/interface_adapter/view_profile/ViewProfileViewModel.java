package interface_adapter.view_profile;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Holds what the profile card shows and tells the card when it changes. */
public class ViewProfileViewModel {
    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private ViewProfileState state = new ViewProfileState();

    public ViewProfileState getState() {
        return state;
    }

    public void setState(ViewProfileState state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange(STATE_PROPERTY, null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}