package use_case.view_shortlist;

/** Output boundary for the View Shortlist use case. */
public interface ViewShortlistOutputBoundary {

  /**
   * Prepares the success response.
   *
   * @param outputData the retrieved shortlist information
   */
  void prepareSuccessView(ViewShortlistOutputData outputData);

  /**
   * Prepares the failure response.
   *
   * @param errorMessage the reason for the failure
   */
  void prepareFailView(String errorMessage);
}