
package interface_adapter.register;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class RegisterViewModel {

    private RegisterState state = new RegisterState();

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public RegisterState getState() {
        return state;
    }

    public void setState(RegisterState state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange("state", null, state);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
