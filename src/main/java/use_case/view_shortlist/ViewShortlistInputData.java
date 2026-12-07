package use_case.view_shortlist;

/** Input data for retrieving a user's shortlist. */
public final class ViewShortlistInputData {
  private final String userId;

  /**
   * Constructs input data for viewing a shortlist.
   *
   * @param userId the ID of the user requesting their shortlist
   */
  public ViewShortlistInputData(String userId) {
    this.userId = userId;
  }

  public String getUserId() {
    return userId;
  }
}
