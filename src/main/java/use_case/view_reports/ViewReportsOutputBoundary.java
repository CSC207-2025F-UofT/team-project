package use_case.view_reports;

/**
 * Output boundary for viewing reports of a food event.
 */
public interface ViewReportsOutputBoundary {

  void prepareSuccessView(ViewReportsOutputData outputData);
}