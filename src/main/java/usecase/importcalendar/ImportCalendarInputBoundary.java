package usecase.importcalendar;

/**
 * What the calendar import (use case 2) can do. The controller calls these methods; the interactor
 * implements them.
 */
public interface ImportCalendarInputBoundary {
  /**
   * Imports events from a calendar source and saves them.
   *
   * @param input which source to read, and which dates to import
   */
  void importCalendar(ImportCalendarInputData input);

  /** Deletes every imported event. */
  void clearCalendar();

  /**
   * Signs out of a calendar source that needs a login, such as Google Calendar.
   *
   * @param sourceType the source to sign out of
   */
  void logout(ImportSourceType sourceType);

  /** Shows the events that are already saved, for example when the app starts. */
  void loadEvents();
}
