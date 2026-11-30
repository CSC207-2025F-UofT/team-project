package interface_adapter.gene;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class GeneInteractionViewModel {

    public static final String STATE_PROPERTY = "state";

    public static final String INTERACTION_DATA_CHANGED =
            "interactionDataChanged";

    private GeneInteractionState state =
            new GeneInteractionState();

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public GeneInteractionState getState() {
        return state;
    }

    public void setState(GeneInteractionState state) {
        this.state = state;
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {

        support.removePropertyChangeListener(listener);
    }

    public void firePropertyChanged() {

        support.firePropertyChange(
                STATE_PROPERTY, null, state);
    }

    public void fireInteractionDataChanged() {

        support.firePropertyChange(
                INTERACTION_DATA_CHANGED, null, state);
    }
}