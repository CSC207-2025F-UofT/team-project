package use_case.log_expense;

/** Input data for choosing which trip expenses are logged against. */
public class LogExpenseSelectTripInputData {

  private final String username;
  private final String tripId;

  /**
   * Creates input data for selecting a trip.
   *
   * @param username the signed-in user whose trips can be chosen
   * @param tripId the trip to switch to, or blank to use the currently open trip
   */
  public LogExpenseSelectTripInputData(String username, String tripId) {
    this.username = username;
    this.tripId = tripId;
  }

  /**
   * Returns the signed-in username.
   *
   * @return the username
   */
  public String getUsername() {
    return username;
  }

  /**
   * Returns the requested trip id.
   *
   * @return the trip id, possibly blank
   */
  public String getTripId() {
    return tripId;
  }
}
