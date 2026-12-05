package use_case.view_results;

/**
 * Output boundary for the View Results use case.
 */
public interface ViewResultsOutputBoundary {

  /**
   * Prepares the view showing the breakdown of an attempt.
   * @param outputData the results to show
   */
  void prepareSuccessView(ViewResultsOutputData outputData);

  /**
   * Prepares the failure view.
   * @param errorMessage what went wrong
   */
  void prepareFailView(String errorMessage);
}