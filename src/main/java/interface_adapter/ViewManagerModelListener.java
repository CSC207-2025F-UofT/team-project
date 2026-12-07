package interface_adapter;

/** Listener that is notified when the View Manager Model changes. */
public interface ViewManagerModelListener {

  /** Update which view is currently being displayed. */
  void viewChanged();
}
