package adapters;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Base class for view models: holds a view's current state and notifies listeners (Observer) when a
 * presenter publishes a new one.
 */
public abstract class ViewModel<T> {
    private final String viewName;
    private final PropertyChangeSupport propertyChangeSupport;
    private T state;

    protected ViewModel(String viewName, T initialState) {
        this.viewName = viewName;
        this.state = initialState;
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    public String getViewName() {
        return viewName;
    }

    public T getState() {
        return state;
    }

    public void setState(T state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        propertyChangeSupport.firePropertyChange("state", null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.addPropertyChangeListener(listener);
    }
}
