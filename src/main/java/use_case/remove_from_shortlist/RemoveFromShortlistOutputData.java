package use_case.remove_from_shortlist;

/** Output data for the Remove from Shortlist use case. */
public final class RemoveFromShortlistOutputData {

  private final String postingId;
  private final String postingTitle;

  /**
   * Constructs the output data for a removed posting.
   *
   * @param postingId the stable identifier of the removed posting
   * @param postingTitle the title of the removed posting
   */
  public RemoveFromShortlistOutputData(String postingId, String postingTitle) {
    this.postingId = postingId;
    this.postingTitle = postingTitle;
  }

  public String getPostingId() {
    return postingId;
  }

  public String getPostingTitle() {
    return postingTitle;
  }
}