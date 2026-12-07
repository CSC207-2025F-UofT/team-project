package interfaceadapters.importcalendar;

import java.time.LocalDateTime;
import usecase.importcalendar.ImportCalendarInputBoundary;
import usecase.importcalendar.ImportCalendarInputData;
import usecase.importcalendar.ImportSourceType;

/** Turns the import screen's button clicks into calls to the calendar import use case. */
public class ImportCalendarController {
  private static final String DEFAULT_CALENDAR_ID = "primary";
  private final ImportCalendarInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the use case to call
   */
  public ImportCalendarController(ImportCalendarInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Imports every event from an .ics file.
   *
   * @param filePath where the .ics file is
   * @param replaceExisting true to delete the saved events first; false to add to them
   */
  public void importFromIcsFile(String filePath, boolean replaceExisting) {
    interactor.importCalendar(
        new ImportCalendarInputData(ImportSourceType.ICS_FILE, filePath, replaceExisting));
  }

  /**
   * Imports events from the student's main Google Calendar.
   *
   * @param replaceExisting true to delete the saved events first; false to add to them
   * @param rangeStart the earliest events to import, or null for no limit
   * @param rangeEnd the latest events to import, or null for no limit
   */
  public void importFromGoogleCalendar(
      boolean replaceExisting, LocalDateTime rangeStart, LocalDateTime rangeEnd) {
    interactor.importCalendar(
        new ImportCalendarInputData(
            ImportSourceType.GOOGLE_CALENDAR,
            DEFAULT_CALENDAR_ID,
            replaceExisting,
            rangeStart,
            rangeEnd));
  }

  /** Deletes every imported event. */
  public void clearCalendar() {
    interactor.clearCalendar();
  }

  /** Signs out of Google Calendar, so the next import asks the student to log in again. */
  public void logoutGoogleCalendar() {
    interactor.logout(ImportSourceType.GOOGLE_CALENDAR);
  }

  /** Shows the saved events, for example when the app starts. */
  public void loadEvents() {
    interactor.loadEvents();
  }
}
