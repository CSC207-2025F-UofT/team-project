package use_case.view_reports;

import entity.Report;

import java.util.List;

/**
 * Stores the reports retrieved for a food event.
 */
public class ViewReportsOutputData {

  private final List<Report> reports;

  public ViewReportsOutputData(List<Report> reports) {
    this.reports = List.copyOf(reports);
  }

  public List<Report> getReports() {
    return reports;

  }
}