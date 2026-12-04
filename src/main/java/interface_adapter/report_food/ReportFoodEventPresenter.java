package interface_adapter.report_food;

import use_case.report_food_event.ReportFoodEventOutputBoundary;
import use_case.report_food_event.ReportFoodEventOutputData;

/**
 * Presenter for reporting a food event.
 */
public class ReportFoodEventPresenter implements ReportFoodEventOutputBoundary {

  private final ReportFoodEventViewModel viewModel;

  public ReportFoodEventPresenter(ReportFoodEventViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(ReportFoodEventOutputData outputData) {
    viewModel.setReportId(outputData.getReportId());
    viewModel.setEventId(outputData.getEventId());
    viewModel.setMessage("Food alert reported successfully.");
    viewModel.setSuccess(true);
  }

  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setReportId("");
    viewModel.setEventId("");
    viewModel.setMessage(errorMessage);
    viewModel.setSuccess(false);
  }
}