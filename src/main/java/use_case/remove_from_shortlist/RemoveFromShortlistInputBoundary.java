package use_case.remove_from_shortlist;

/** Input boundary for the Remove from Shortlist use case. */
public interface RemoveFromShortlistInputBoundary {

  /**
   * Removes a posting from the user's shortlist.
   *
   * @param inputData the removal request
   */
  void execute(RemoveFromShortlistInputData inputData);
}