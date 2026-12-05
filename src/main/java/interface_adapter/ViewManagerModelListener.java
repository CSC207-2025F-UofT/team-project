package interface_adapter;

/**
 * Listener notified when the active view in {@link ViewManagerModel} changes.
 */
public interface ViewManagerModelListener {
  /**
   * Invoked when the active view name has been updated.
   */
  void viewChanged();
}
