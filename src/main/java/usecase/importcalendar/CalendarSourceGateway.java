package usecase.importcalendar;

import entity.Event;
import java.util.List;

/** Interface for fetching events from different external calendar sources. */
public interface CalendarSourceGateway {

  /**
   * Returns the type of the calendar source.
   *
   * @return the type of the calendar source
   */
  ImportSourceType getSourceType();

  /**
   * Fetches events from the calendar source.
   *
   * @param input the input data for the import
   * @return the list of events
   * @throws CalendarImportException if the source cannot be read or parsed
   */
  List<Event> fetchEvents(ImportCalendarInputData input) throws CalendarImportException;

  /**
   * Signs out of the calendar source by deleting any saved login.
   *
   * <p>Sources without a login (such as an .ics file) can keep this default, which does nothing.
   *
   * @throws CalendarImportException if the saved login could not be deleted
   */
  default void clearCredentials() throws CalendarImportException {}
}
