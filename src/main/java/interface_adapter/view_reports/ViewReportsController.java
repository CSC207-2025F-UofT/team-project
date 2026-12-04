package interface_adapter.view_reports;

import use_case.view_reports.ViewReportsInputBoundary;
import use_case.view_reports.ViewReportsInputData;

/**
 * Controller for viewing reports of a food event.
 */
public class ViewReportsController {

  private final ViewReportsInputBoundary interactor;

  public ViewReportsController(
      ViewReportsInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String eventId) {

    ViewReportsInputData inputData =
        new ViewReportsInputData(eventId);

    interactor.execute(inputData);
  }
}