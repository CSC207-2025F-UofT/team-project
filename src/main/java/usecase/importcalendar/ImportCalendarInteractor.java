package usecase.importcalendar;

import entity.Event;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import usecase.EventDataAccessInterface;

/**
 * The calendar import use case (use case 2): imports, clears and lists calendar events.
 *
 * <p>Each calendar source (an .ics file, Google Calendar, ...) has its own gateway. The interactor
 * picks the right one for the source the student chose, so adding a new source needs a new gateway
 * but no change here.
 */
public class ImportCalendarInteractor implements ImportCalendarInputBoundary {
  private final EventDataAccessInterface eventStorage;
  private final ImportCalendarOutputBoundary importCalendarPresenter;
  private final Map<ImportSourceType, CalendarSourceGateway> gateways =
      new EnumMap<>(ImportSourceType.class);

  /**
   * Creates the interactor.
   *
   * @param eventStorage where imported events are saved
   * @param importCalendarPresenter where results and error messages are sent
   * @param calendarGateways one gateway per supported source; null entries are skipped
   */
  public ImportCalendarInteractor(
      EventDataAccessInterface eventStorage,
      ImportCalendarOutputBoundary importCalendarPresenter,
      List<CalendarSourceGateway> calendarGateways) {
    this.eventStorage = eventStorage;
    this.importCalendarPresenter = importCalendarPresenter;
    if (calendarGateways != null) {
      for (CalendarSourceGateway gateway : calendarGateways) {
        if (gateway != null) {
          gateways.put(gateway.getSourceType(), gateway);
        }
      }
    }
  }

  @Override
  public void importCalendar(ImportCalendarInputData input) {
    if (input == null || input.getSourceType() == null) {
      importCalendarPresenter.prepareFailView("Please select a calendar source.");
      return;
    }

    if (input.getRangeStart() != null
        && input.getRangeEnd() != null
        && !input.getRangeEnd().isAfter(input.getRangeStart())) {
      importCalendarPresenter.prepareFailView("End time must be after start time.");
      return;
    }

    CalendarSourceGateway gateway = gateways.get(input.getSourceType());
    if (gateway == null) {
      importCalendarPresenter.prepareFailView(
          "Unsupported calendar source: " + input.getSourceType());
      return;
    }
    List<Event> fetchedEvents;
    try {
      fetchedEvents = gateway.fetchEvents(input);
    } catch (CalendarImportException e) {
      importCalendarPresenter.prepareFailView(e.getMessage());
      return;
    }

    if (input.isReplaceExisting()) {
      eventStorage.deleteAllEvents();
    }
    for (Event event : fetchedEvents) {
      eventStorage.saveEvent(event);
    }

    presentEvents(fetchedEvents.size(), "Imported " + fetchedEvents.size() + " events.");
  }

  @Override
  public void clearCalendar() {
    boolean deleted = eventStorage.deleteAllEvents();
    if (!deleted) {
      importCalendarPresenter.prepareFailView("No events to clear, or failed to clear events.");
      return;
    }
    presentEvents(0, "Cleared all events.");
  }

  @Override
  public void logout(ImportSourceType sourceType) {
    CalendarSourceGateway gateway = gateways.get(sourceType);
    if (gateway == null) {
      importCalendarPresenter.prepareFailView("Unsupported calendar source: " + sourceType);
      return;
    }
    try {
      gateway.clearCredentials();
    } catch (CalendarImportException e) {
      importCalendarPresenter.prepareFailView(e.getMessage());
      return;
    }
    presentEvents(0, "Signed out of " + sourceType + ".");
  }

  @Override
  public void loadEvents() {
    int count = eventStorage.getAllEvents().size();
    String statusMessage;
    if (count == 0) {
      statusMessage = "No events imported yet.";
    } else {
      statusMessage = "Loaded " + count + " saved events.";
    }
    presentEvents(0, statusMessage);
  }

  private void presentEvents(int importedCount, String statusMessage) {
    List<EventData> rows = new ArrayList<>();
    for (Event event : eventStorage.getAllEvents()) {
      rows.add(
          new EventData(
              event.getId(),
              event.getTitle(),
              event.getDescription(),
              event.getStart(),
              event.getEnd()));
    }
    importCalendarPresenter.prepareSuccessView(
        new ImportCalendarOutputData(rows, importedCount, statusMessage));
  }
}
