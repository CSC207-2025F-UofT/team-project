package interfaceadapters.importcalendar;

import java.util.List;

/**
 * What the import screen shows: the event rows, a status message, and an error message if the last
 * action failed.
 */
public class ImportCalendarState {
  private final List<EventRow> eventRows;
  private final String statusMessage;
  private final String errorMessage;

  /**
   * Creates the state. The list is copied, so later changes to it have no effect.
   *
   * @param eventRows the events to show
   * @param statusMessage a short message, e.g. "Imported 5 events."
   * @param errorMessage the error to show, or null if the last action worked
   */
  public ImportCalendarState(List<EventRow> eventRows, String statusMessage, String errorMessage) {
    this.eventRows = List.copyOf(eventRows);
    this.statusMessage = statusMessage;
    this.errorMessage = errorMessage;
  }

  /**
   * Returns what the screen shows before anything is imported.
   *
   * @return a state with no events and no error
   */
  public static ImportCalendarState empty() {
    return new ImportCalendarState(List.of(), "No events imported yet.", null);
  }

  /**
   * Returns a copy of this state with an error message added.
   *
   * @param message the error to show
   * @return the new state; this one is not changed
   */
  public ImportCalendarState withError(String message) {
    return new ImportCalendarState(eventRows, statusMessage, message);
  }

  public List<EventRow> getEventRows() {
    return eventRows;
  }

  public String getStatusMessage() {
    return statusMessage;
  }

  public String getErrorMessage() {
    return errorMessage;
  }
}
