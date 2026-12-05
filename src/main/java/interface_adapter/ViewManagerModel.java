package interface_adapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the name of the currently active view and notifies listeners on view changes.
 */
public class ViewManagerModel {

  private final List<ViewManagerModelListener> listeners = new ArrayList<>();

  private String currentViewName = "";

  public String getCurrentViewName() {
    return this.currentViewName;
  }

  public void setState(String currentViewName) {
    this.currentViewName = currentViewName;
  }

  /**
   * Registers a listener to be notified when the active view changes.
   *
   * @param listener the listener to add
   */
  public void addListener(ViewManagerModelListener listener) {
    listeners.add(listener);
  }

  /**
   * Notifies all registered listeners that the active view has changed.
   */
  public void notifyViewChanged() {
    for (ViewManagerModelListener listener : listeners) {
      listener.viewChanged();
    }
  }
}
