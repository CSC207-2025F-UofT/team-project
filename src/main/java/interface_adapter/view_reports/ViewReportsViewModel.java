package interface_adapter.view_reports;

import java.util.List;

/**
 * Stores the display information for reports.
 */
public class ViewReportsViewModel {

  private List<String> reports = List.of();

  public List<String> getReports() {
    return reports;
  }

  public void setReports(List<String> reports) {
    this.reports = List.copyOf(reports);
  }

  public boolean isReported() {
    return !reports.isEmpty();
  }
}