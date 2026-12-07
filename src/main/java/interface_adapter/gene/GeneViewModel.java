package interface_adapter.gene;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class GeneViewModel {

    public static final String STATE_PROPERTY = "state";
    public static final String GENE_DATA_CHANGED = "geneDataChanged";

    private GeneState state = new GeneState();

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public GeneState getState() {
        return state;
    }

    public void setState(GeneState state) {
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

    public void fireGeneDataChanged() {
        support.firePropertyChange(
                GENE_DATA_CHANGED, null, state);
    }
}