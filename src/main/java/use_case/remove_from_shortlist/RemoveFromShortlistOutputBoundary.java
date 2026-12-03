package use_case.remove_from_shortlist;

/** Output boundary for the Remove from Shortlist use case. */
public interface RemoveFromShortlistOutputBoundary {

  /**
   * Presents a successful removal.
   *
   * @param outputData information about the removed posting
   */
  void prepareSuccessView(RemoveFromShortlistOutputData outputData);

  /**
   * Presents a failed removal.
   *
   * @param errorMessage description of the failure
   */
  void prepareFailView(String errorMessage);
}
