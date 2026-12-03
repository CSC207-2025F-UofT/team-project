package use_case.view_reports;

import entity.Report;

import java.util.List;

/**
 * Interactor responsible for retrieving reports of a food event.
 */
public class ViewReportsInteractor
    implements ViewReportsInputBoundary {

  private final ViewReportsDataAccessInterface dataAccess;
  private final ViewReportsOutputBoundary presenter;

  public ViewReportsInteractor(
      ViewReportsDataAccessInterface dataAccess,
      ViewReportsOutputBoundary presenter) {

    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(ViewReportsInputData inputData) {

    List<Report> reports =
        dataAccess.getReportsForEvent(
            inputData.getEventId()
        );

    ViewReportsOutputData outputData =
        new ViewReportsOutputData(reports);

    presenter.prepareSuccessView(outputData);
  }
}