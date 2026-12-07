package use_case.view_reports;

/**
 * Stores the input data for viewing reports of a food event.
 */
public class ViewReportsInputData {

  private final String eventId;

  public ViewReportsInputData(String eventId) {
    this.eventId = eventId;
  }

  public String getEventId() {
    return eventId;
  }
}