package use_case.menu_bar;

/**
 * The output boundary for the Switch View Use Case.
 */
public interface SwitchViewOutputBoundary {
  /**
   * Prepares the success view after a view switch has been requested.
   *
   * @param viewName the name of the view to switch to
   */
  void prepareSuccessView(String viewName);
}
