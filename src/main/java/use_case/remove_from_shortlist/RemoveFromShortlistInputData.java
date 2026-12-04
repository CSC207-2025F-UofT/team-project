package use_case.remove_from_shortlist;

/** Input data for the Remove from Shortlist use case. */
public final class RemoveFromShortlistInputData {

  private final String userId;
  private final String postingId;

  /**
   * Constructs input data for removing a saved posting.
   *
   * @param userId the identifier of the user
   * @param postingId the stable identifier of the posting
   */
  public RemoveFromShortlistInputData(String userId, String postingId) {
    this.userId = userId;
    this.postingId = postingId;
  }

  public String getUserId() {
    return userId;
  }

  public String getPostingId() {
    return postingId;
  }
}