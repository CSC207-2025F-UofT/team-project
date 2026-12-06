package use_case.view_dashboard;

/** Entry point of the View Dashboard use case. */
public interface ViewDashboardInputBoundary {
  /** Gathers the user's quests by status; the result goes to the output boundary. */
  void execute(ViewDashboardInputData inputData);
}
