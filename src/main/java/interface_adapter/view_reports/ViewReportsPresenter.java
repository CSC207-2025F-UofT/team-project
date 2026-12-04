package interface_adapter.view_reports;

import entity.Report;
import entity.ReportReason;
import use_case.view_reports.ViewReportsOutputBoundary;
import use_case.view_reports.ViewReportsOutputData;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Converts reports into display information.
 */
public class ViewReportsPresenter
    implements ViewReportsOutputBoundary {

  private final ViewReportsViewModel viewModel;

  public ViewReportsPresenter(
      ViewReportsViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(
      ViewReportsOutputData outputData) {

    List<String> displayReports = new ArrayList<>();

    DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern(
            "MMM d, yyyy h:mm a",
            java.util.Locale.ENGLISH
        );

    for (Report report : outputData.getReports()) {

      String reason;

      switch (report.getReason()) {
        case NO_LONGER_AVAILABLE:
          reason = "No longer available";
          break;

        case INCORRECT_FOOD_INFORMATION:
          reason = "Incorrect food information";
          break;

        default:
          reason = "Other";
      }

      if (report.getReason() == ReportReason.OTHER
          && report.getCustomReason() != null) {

        reason += ": " + report.getCustomReason();
      }

      String displayText = reason
          + "\n"
          + report.getReportedAt().format(formatter);

      displayReports.add(displayText);
    }

    viewModel.setReports(displayReports);
  }
}