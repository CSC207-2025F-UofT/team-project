package use_case.menu_bar;

/**
 * The input boundary for the Switch View Use Case.
 */
public interface SwitchViewInputBoundary {
  /**
   * Executes the Switch View Use Case to switch to the specified view.
   *
   * @param viewName the name of the view to switch to
   */
  void execute(String viewName);
}
