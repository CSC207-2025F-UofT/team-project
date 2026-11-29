package interface_adapter.set_profile_picture;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Holds the result of changing the picture and tells the card when it changes. */
public class SetProfilePictureViewModel {
    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private SetProfilePictureState state = new SetProfilePictureState();

    public SetProfilePictureState getState() {
        return state;
    }

    public void setState(SetProfilePictureState state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange(STATE_PROPERTY, null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}