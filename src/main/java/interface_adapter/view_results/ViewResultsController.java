package interface_adapter.view_results;

import use_case.view_results.ViewResultsInputBoundary;
import use_case.view_results.ViewResultsInputData;

/**
 * Controller for the View Results use case.
 */
public class ViewResultsController {
  private final ViewResultsInputBoundary viewResultsInteractor;

  public ViewResultsController(ViewResultsInputBoundary viewResultsInteractor) {
    this.viewResultsInteractor = viewResultsInteractor;
  }

  /**
   * Shows the results of a saved attempt.
   * @param attemptId the id of the attempt
   */
  public void execute(String attemptId) {
    viewResultsInteractor.execute(new ViewResultsInputData(attemptId));
  }
}