package usecase.importcalendar;

import java.util.List;

/** The result of a calendar import action: the saved events plus a status message. */
public class ImportCalendarOutputData {
  private final List<EventData> events;
  private final int importedCount;
  private final String statusMessage;

  /**
   * Creates the output data. The list is copied, so later changes to it have no effect.
   *
   * @param events every saved event
   * @param importedCount how many events were just imported (0 when nothing was imported)
   * @param statusMessage a short message for the student, e.g. "Imported 5 events."
   */
  public ImportCalendarOutputData(List<EventData> events, int importedCount, String statusMessage) {
    this.events = List.copyOf(events);
    this.importedCount = importedCount;
    this.statusMessage = statusMessage;
  }

  // getters
  public List<EventData> getEvents() {
    return events;
  }

  public int getImportedCount() {
    return importedCount;
  }

  public String getStatusMessage() {
    return statusMessage;
  }
}
