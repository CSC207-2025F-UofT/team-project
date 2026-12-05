package use_case.view_shortlist;

/** Input boundary for the View Shortlist use case. */
public interface ViewShortlistInputBoundary {

  /**
   * Executes the View Shortlist use case.
   *
   * @param inputData the input data containing the user ID
   */
  void execute(ViewShortlistInputData inputData);
}