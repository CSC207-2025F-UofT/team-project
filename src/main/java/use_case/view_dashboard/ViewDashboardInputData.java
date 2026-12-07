package use_case.view_dashboard;

/** Whose dashboard to show. */
public class ViewDashboardInputData {

  private final String username;

  /** Creates the input for the given user's dashboard. */
  public ViewDashboardInputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
