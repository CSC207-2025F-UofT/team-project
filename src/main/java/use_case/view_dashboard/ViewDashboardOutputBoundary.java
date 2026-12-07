package use_case.view_dashboard;

/** Receives the user's dashboard. */
public interface ViewDashboardOutputBoundary {

  /** Shows the user's quests grouped by status and their total EXP. */
  void prepareSuccessView(ViewDashboardOutputData outputData);

  /** Shows why the dashboard could not be loaded. */
  void prepareFailView(String errorMessage);
}
