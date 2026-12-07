package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class ViewManagerModel {
    public static final String ACTIVE_VIEW = "activeView";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private String activeView;

    public String getActiveView() {
        return activeView;
    }

    public void setActiveView(String activeView) {
        String old = this.activeView;
        this.activeView = activeView;
        support.firePropertyChange(ACTIVE_VIEW, old, activeView);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
