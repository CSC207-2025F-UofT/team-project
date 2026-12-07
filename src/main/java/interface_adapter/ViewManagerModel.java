package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Remembers which screen is showing and tells listeners when it changes. */
public class ViewManagerModel {
  private String activeView;
  private final PropertyChangeSupport support = new PropertyChangeSupport(this);

  public String getActiveView() {
    return activeView;
  }

  public void setActiveView(String activeView) {
    this.activeView = activeView;
  }

  /** Notifies listeners that the active view changed. */
  public void firePropertyChanged() {
    support.firePropertyChange("view", null, activeView);
  }

  /** Registers a listener that is told whenever the active view changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}