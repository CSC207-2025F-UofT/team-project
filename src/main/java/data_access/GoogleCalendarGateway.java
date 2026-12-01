package data_access;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.client.auth.oauth2.TokenResponseException;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import java.nio.file.Files;
import java.nio.file.Path;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.EventDateTime;
import com.google.api.services.calendar.model.Events;
import entity.Event;
import use_case.import_calendar.CalendarImportException;
import use_case.import_calendar.CalendarSourceGateway;
import use_case.import_calendar.ImportCalendarInputData;
import use_case.import_calendar.ImportSourceType;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class GoogleCalendarGateway implements CalendarSourceGateway {
    /**
     * Application name.
     */
    private static final String APPLICATION_NAME = "Clean Merge";
    /**
     * Global instance of the JSON factory.
     */
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    /**
     * Directory to store authorization tokens for this application.
     */
    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    /**
     * Global instance of the scopes required by this quickstart.
     * If modifying these scopes, delete your previously saved tokens/ folder.
     */
    private static final List<String> SCOPES =
            Collections.singletonList(CalendarScopes.CALENDAR_READONLY);
    private static final String CREDENTIALS_FILE_PATH = "/google-calendar-credentials.json";

    private volatile LocalServerReceiver activeReceiver;

    @Override
    public ImportSourceType getSourceType() {
        return ImportSourceType.GOOGLE_CALENDAR;
    }

    private Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT)
            throws IOException {
        stopActiveReceiver();
        // Load client secrets.
        InputStream in = GoogleCalendarGateway.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
        if (in == null) {
            throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
        }
        GoogleClientSecrets clientSecrets =
                GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

        // Build flow and trigger user authorization request.
        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
                .setAccessType("offline")
                .setApprovalPrompt("force")
                .build();
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().build();
        activeReceiver = receiver;
        try {
            return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
        } finally {
            receiver.stop();
            if (activeReceiver == receiver) {
                activeReceiver = null;
            }
        }
    }

    private void clearStoredTokens() throws IOException {
        Files.deleteIfExists(Path.of(TOKENS_DIRECTORY_PATH, "StoredCredential"));
    }

    private Events executeEventsRequest(NetHttpTransport httpTransport,
                                        ImportCalendarInputData input) throws IOException {
        Calendar service =
                new Calendar.Builder(httpTransport, JSON_FACTORY, getCredentials(httpTransport))
                        .setApplicationName(APPLICATION_NAME)
                        .build();

        Calendar.Events.List request = service.events().list(input.getSourceIdentifier())
                .setOrderBy("startTime")
                .setSingleEvents(true);

        if (input.getRangeStart() != null) {
            request.setTimeMin(toGoogleDateTime(input.getRangeStart()));
        }
        if (input.getRangeEnd() != null) {
            request.setTimeMax(toGoogleDateTime(input.getRangeEnd()));
        }

        return request.execute();
    }

    private void stopActiveReceiver() {
        LocalServerReceiver previous = activeReceiver;
        activeReceiver = null;
        if (previous != null) {
            try {
                previous.stop();
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    public List<Event> fetchEvents(ImportCalendarInputData input) throws CalendarImportException {
        String calendarId = input.getSourceIdentifier();
        if (calendarId == null || calendarId.isBlank()) {
            throw new CalendarImportException("Please choose a Google Calendar to import.");
        }

        try {
            // Build a new authorized API client service.
            final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
            Events events;
            try {
                events = executeEventsRequest(HTTP_TRANSPORT, input);
            } catch (TokenResponseException e) {
                clearStoredTokens();
                events = executeEventsRequest(HTTP_TRANSPORT, input);
            } catch (GoogleJsonResponseException e) {
                if (e.getStatusCode() == 401) {
                    clearStoredTokens();
                    events = executeEventsRequest(HTTP_TRANSPORT, input);
                } else {
                    throw e;
                }
            }

            List<Event> result = new ArrayList<>();
            List<com.google.api.services.calendar.model.Event> items = events.getItems();
            if (items != null) {
                for (com.google.api.services.calendar.model.Event googleEvent : items) {
                    Event converted = convertEvent(googleEvent);
                    if (converted != null) {
                        result.add(converted);
                    }
                }
            }
            return result;

        } catch (IOException | GeneralSecurityException e) {
            throw new CalendarImportException("Failed to fetch events from Google Calendar.", e);
        }

    }

    @Override
    public void clearCredentials() throws CalendarImportException {
        stopActiveReceiver();
        try {
            clearStoredTokens();
        } catch (IOException e) {
            throw new CalendarImportException("Failed to sign out of Google Calendar.", e);
        }
    }

    private Event convertEvent(com.google.api.services.calendar.model.Event googleEvent) {
        LocalDateTime start = toLocalDateTime(googleEvent.getStart());
        LocalDateTime end = toLocalDateTime(googleEvent.getEnd());
        if (start == null || end == null || !end.isAfter(start)) {
            return null;
        }
        String id = null;
        if (googleEvent.getId() != null && !googleEvent.getId().isBlank()) {
            id = "gcal:" + googleEvent.getId();
        } else {
            id = UUID.randomUUID().toString();
        }
        String title = null;
        if (googleEvent.getSummary() != null && !googleEvent.getSummary().isBlank()) {
            title = googleEvent.getSummary();
        } else {
            title = "(No Title)";
        }
        return new Event(id, title, googleEvent.getDescription(), start, end);
    }

    private LocalDateTime toLocalDateTime(EventDateTime eventDateTime) {
        if (eventDateTime == null) {
            return null;
        }
        if (eventDateTime.getDateTime() != null) {
            return Instant.ofEpochMilli(eventDateTime.getDateTime().getValue())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
        }
        if (eventDateTime.getDate() != null) {
            return LocalDate.parse(eventDateTime.getDate().toStringRfc3339()).atStartOfDay();
        }
        return null;
    }

    private DateTime toGoogleDateTime(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        long millis = localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return new DateTime(millis);
    }
}
