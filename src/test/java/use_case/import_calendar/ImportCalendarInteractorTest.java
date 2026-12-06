package use_case.import_calendar;

import data_access.InMemoryDataAccessObject;
import entity.Event;
import org.junit.jupiter.api.Test;
import use_case.EventDataAccessInterface;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImportCalendarInteractorTest {

    // Records presenter calls so assertions run in the test body (matches CSC207 test_examples).
    private static class OutputRecorder implements ImportCalendarOutputBoundary {
        ImportCalendarOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(ImportCalendarOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }
    }

    private static class FakeGateway implements CalendarSourceGateway {
        private final ImportSourceType sourceType;
        private final List<Event> eventsToReturn;
        private final CalendarImportException fetchException;
        private final CalendarImportException logoutException;
        ImportCalendarInputData lastInput;
        int clearCredentialsCalls;

        FakeGateway(ImportSourceType sourceType, List<Event> eventsToReturn) {
            this(sourceType, eventsToReturn, null, null);
        }

        FakeGateway(ImportSourceType sourceType,
                    List<Event> eventsToReturn,
                    CalendarImportException fetchException,
                    CalendarImportException logoutException) {
            this.sourceType = sourceType;
            this.eventsToReturn = new ArrayList<>(eventsToReturn);
            this.fetchException = fetchException;
            this.logoutException = logoutException;
        }

        @Override
        public ImportSourceType getSourceType() {
            return sourceType;
        }

        @Override
        public List<Event> fetchEvents(ImportCalendarInputData input) throws CalendarImportException {
            lastInput = input;
            if (fetchException != null) {
                throw fetchException;
            }
            return new ArrayList<>(eventsToReturn);
        }

        @Override
        public void clearCredentials() throws CalendarImportException {
            clearCredentialsCalls++;
            if (logoutException != null) {
                throw logoutException;
            }
        }
    }

    private static Event sampleEvent(String id, String title, int startHour, int endHour) {
        return new Event(
                id,
                title,
                "Description for " + title,
                LocalDateTime.of(2026, 12, 7, startHour, 0),
                LocalDateTime.of(2026, 12, 7, endHour, 0)
        );
    }

    @Test
    void successImportKeepExistingTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        eventRepository.saveEvent(sampleEvent("old:1", "Existing Class", 9, 10));

        Event lecture = sampleEvent("ics:1", "CSC207 Lecture", 10, 11);
        FakeGateway icsGateway = new FakeGateway(ImportSourceType.ICS_FILE, List.of(lecture));
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, Arrays.asList(null, icsGateway));
        ImportCalendarInputData inputData =
                new ImportCalendarInputData(ImportSourceType.ICS_FILE, "classes.ics", false);
        interactor.importCalendar(inputData);

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertEquals(1, recorder.success.getImportedCount());
        assertEquals("Imported 1 events.", recorder.success.getStatusMessage());
        assertEquals(2, recorder.success.getEvents().size());
        assertEquals(2, eventRepository.getAllEvents().size());
        assertNotNull(eventRepository.getEvent("old:1"));
        assertNotNull(eventRepository.getEvent("ics:1"));

        EventData imported = recorder.success.getEvents().get(1);
        assertEquals("ics:1", imported.getId());
        assertEquals("CSC207 Lecture", imported.getTitle());
        assertEquals("Description for CSC207 Lecture", imported.getDescription());
        assertEquals(lecture.getStart(), imported.getStart());
        assertEquals(lecture.getEnd(), imported.getEnd());
    }

    @Test
    void successImportReplaceExistingTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        eventRepository.saveEvent(sampleEvent("old:1", "Old Event", 9, 10));

        Event fresh = sampleEvent("ics:2", "Fresh Event", 14, 15);
        FakeGateway icsGateway = new FakeGateway(ImportSourceType.ICS_FILE, List.of(fresh));
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of(icsGateway));
        interactor.importCalendar(new ImportCalendarInputData(ImportSourceType.ICS_FILE, "fresh.ics", true));

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertEquals(1, eventRepository.getAllEvents().size());
        assertNull(eventRepository.getEvent("old:1"));
        assertNotNull(eventRepository.getEvent("ics:2"));
        assertEquals(1, recorder.success.getEvents().size());
    }

    @Test
    void successImportWithDateRangeTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        Event meeting = sampleEvent("gcal:1", "Team Standup", 15, 16);
        FakeGateway googleGateway = new FakeGateway(ImportSourceType.GOOGLE_CALENDAR, List.of(meeting));
        OutputRecorder recorder = new OutputRecorder();

        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 8, 0, 0);
        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of(googleGateway));
        interactor.importCalendar(new ImportCalendarInputData(
                ImportSourceType.GOOGLE_CALENDAR, "primary", false, start, end));

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertEquals(start, googleGateway.lastInput.getRangeStart());
        assertEquals(end, googleGateway.lastInput.getRangeEnd());
        assertEquals(1, eventRepository.getAllEvents().size());
    }

    @Test
    void failureNullSourceTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        OutputRecorder recorder = new OutputRecorder();
        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of());

        interactor.importCalendar(null);
        assertNull(recorder.success);
        assertEquals("Please select a calendar source.", recorder.failure);

        recorder = new OutputRecorder();
        interactor = new ImportCalendarInteractor(eventRepository, recorder, List.of());
        interactor.importCalendar(new ImportCalendarInputData(null, "classes.ics", false));
        assertNull(recorder.success);
        assertEquals("Please select a calendar source.", recorder.failure);
    }

    @Test
    void failureInvalidDateRangeTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        FakeGateway googleGateway = new FakeGateway(ImportSourceType.GOOGLE_CALENDAR, List.of());
        OutputRecorder recorder = new OutputRecorder();
        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of(googleGateway));

        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 5, 0, 0);
        interactor.importCalendar(new ImportCalendarInputData(
                ImportSourceType.GOOGLE_CALENDAR, "primary", false, start, end));

        assertNull(recorder.success);
        assertEquals("End time must be after start time.", recorder.failure);
        assertNull(googleGateway.lastInput);
    }

    @Test
    void failureUnsupportedSourceTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        OutputRecorder recorder = new OutputRecorder();
        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, null);

        interactor.importCalendar(new ImportCalendarInputData(
                ImportSourceType.GOOGLE_CALENDAR, "primary", false));

        assertNull(recorder.success);
        assertEquals("Unsupported calendar source: Google Calendar", recorder.failure);
    }

    @Test
    void failureGatewayExceptionPreservesExistingEventsTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        eventRepository.saveEvent(sampleEvent("old:1", "Keep Me", 9, 10));

        FakeGateway failingGateway = new FakeGateway(
                ImportSourceType.GOOGLE_CALENDAR,
                List.of(),
                new CalendarImportException("Failed to fetch events from Google Calendar."),
                null);
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of(failingGateway));
        interactor.importCalendar(new ImportCalendarInputData(
                ImportSourceType.GOOGLE_CALENDAR, "primary", true));

        assertNull(recorder.success);
        assertEquals("Failed to fetch events from Google Calendar.", recorder.failure);
        assertEquals(1, eventRepository.getAllEvents().size());
        assertNotNull(eventRepository.getEvent("old:1"));
    }

    @Test
    void successClearCalendarTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        eventRepository.saveEvent(sampleEvent("e1", "Lecture", 10, 11));
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of());
        interactor.clearCalendar();

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertTrue(eventRepository.getAllEvents().isEmpty());
        assertTrue(recorder.success.getEvents().isEmpty());
        assertEquals("Cleared all events.", recorder.success.getStatusMessage());
    }

    @Test
    void failureClearEmptyCalendarTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of());
        interactor.clearCalendar();

        assertNull(recorder.success);
        assertEquals("No events to clear, or failed to clear events.", recorder.failure);
    }

    @Test
    void successLogoutTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        eventRepository.saveEvent(sampleEvent("gcal:1", "Saved Event", 10, 11));

        FakeGateway googleGateway = new FakeGateway(ImportSourceType.GOOGLE_CALENDAR, List.of());
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of(googleGateway));
        interactor.logout(ImportSourceType.GOOGLE_CALENDAR);

        assertEquals(1, googleGateway.clearCredentialsCalls);
        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertEquals("Signed out of Google Calendar.", recorder.success.getStatusMessage());
        assertEquals(1, recorder.success.getEvents().size());
    }

    @Test
    void failureLogoutUnsupportedSourceTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of());
        interactor.logout(ImportSourceType.GOOGLE_CALENDAR);

        assertNull(recorder.success);
        assertEquals("Unsupported calendar source: Google Calendar", recorder.failure);
    }

    @Test
    void failureLogoutGatewayExceptionTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        FakeGateway failingGateway = new FakeGateway(
                ImportSourceType.GOOGLE_CALENDAR,
                List.of(),
                null,
                new CalendarImportException("Failed to sign out of Google Calendar."));
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of(failingGateway));
        interactor.logout(ImportSourceType.GOOGLE_CALENDAR);

        assertEquals(1, failingGateway.clearCredentialsCalls);
        assertNull(recorder.success);
        assertEquals("Failed to sign out of Google Calendar.", recorder.failure);
    }

    @Test
    void successLoadEmptyEventsTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of());
        interactor.loadEvents();

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertTrue(recorder.success.getEvents().isEmpty());
        assertEquals("No events to imported yet.", recorder.success.getStatusMessage());
    }

    @Test
    void successLoadSavedEventsTest() {
        EventDataAccessInterface eventRepository = new InMemoryDataAccessObject();
        eventRepository.saveEvent(sampleEvent("e1", "Lecture", 10, 11));
        eventRepository.saveEvent(sampleEvent("e2", "Lab", 14, 16));
        OutputRecorder recorder = new OutputRecorder();

        ImportCalendarInputBoundary interactor = new ImportCalendarInteractor(
                eventRepository, recorder, List.of());
        interactor.loadEvents();

        assertNotNull(recorder.success);
        assertNull(recorder.failure);
        assertEquals(2, recorder.success.getEvents().size());
        assertEquals("Loaded 2 saved events.", recorder.success.getStatusMessage());
    }
}
