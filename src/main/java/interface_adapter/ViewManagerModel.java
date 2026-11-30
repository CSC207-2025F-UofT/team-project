package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the name of the view that should currently be showing. The
 * ViewManager listens for changes here and flips the CardLayout to match.
 */
public class ViewManagerModel {

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private String state;

  public String getState() {
    return state;
  }

  public void setState(String state) {
    this.state = state;
  }

  /**
   * Notifies the ViewManager that the state above should now be shown.
   */
  public void firePropertyChanged() {
    support.firePropertyChange("state", null, this.state);
  }

  /**
   * Registers a listener to be notified when the state changes.
   * */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
