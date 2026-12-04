package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Base class for view models. A view model holds a state object and notifies
 * its listeners (views) when that state changes.
 * @param <T> the type of state this view model holds
 */
public class ViewModel<T> {
  private final String viewName;
  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private T state;

  /**
   * Creates a view model.
   * @param viewName the name of the view this model belongs to
   */
  public ViewModel(String viewName) {
    this.viewName = viewName;
  }

  /**
   * Returns the name of the view this model belongs to.
   * @return the view name
   */
  public String getViewName() {
    return viewName;
  }

  /**
   * Returns the current state.
   * @return the state
   */
  public T getState() {
    return state;
  }

  /**
   * Replaces the state. Call firePropertyChanged() afterwards to update the view.
   * @param state the new state
   */
  public void setState(T state) {
    this.state = state;
  }

  /**
   * Tells listeners that the state has changed, using the property name "state".
   */
  public void firePropertyChanged() {
    support.firePropertyChange("state", null, state);
  }

  /**
   * Tells listeners that the given property has changed.
   * @param propertyName the property that changed
   */
  public void firePropertyChanged(String propertyName) {
    support.firePropertyChange(propertyName, null, state);
  }

  /**
   * Registers a listener (usually a view) to be told when the state changes.
   * @param listener the listener to add
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}