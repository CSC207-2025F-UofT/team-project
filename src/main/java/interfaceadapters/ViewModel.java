package interfaceadapters;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the current state of one screen and tells the view whenever it changes (the Observer
 * pattern).
 *
 * <p>{@code S} is a type parameter: a placeholder for the state class, filled in when the view
 * model is created, e.g. {@code ViewModel<TaskListState>}. So one class works for every screen.
 *
 * @param <S> the type of state this view model holds
 */
public class ViewModel<S> {

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private S state;

  /**
   * Creates a view model.
   *
   * @param initialState the state to show before anything happens
   */
  public ViewModel(S initialState) {
    this.state = initialState;
  }

  public S getState() {
    return state;
  }

  /**
   * Replaces the state and notifies every listener (for example the view), which then redraws.
   *
   * @param newState the new state
   */
  public void setState(S newState) {
    S old = this.state;
    this.state = newState;
    support.firePropertyChange("state", old, newState); // calls propertyChange on TaskListView
  }

  /**
   * Registers a listener to be told about every state change. The view calls this.
   *
   * @param listener the object to notify
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
