package dataaccess;

import entity.Event;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import usecase.importcalendar.CalendarImportException;
import usecase.importcalendar.CalendarSourceGateway;
import usecase.importcalendar.ImportCalendarInputData;

/**
 * Base gateway implementing the Template Method pattern for importing calendar events.
 *
 * <p>Defines the fixed import workflow in {@link #fetchEvents(ImportCalendarInputData)}: validate
 * the source identifier, run optional source-specific validation, load raw events from the external
 * source, and normalize valid entries into {@link Event} entities.
 */
public abstract class AbstractCalendarGateway implements CalendarSourceGateway {

  private static final String DEFAULT_TITLE = "(No Title)";

  /**
   * Template method that coordinates the common calendar import pipeline.
   *
   * @param input the import parameters chosen by the student
   * @return normalized, valid domain events fetched from the source
   * @throws CalendarImportException if validation fails or the source cannot be read
   */
  @Override
  public final List<Event> fetchEvents(ImportCalendarInputData input)
      throws CalendarImportException {
    if (input == null
        || input.getSourceIdentifier() == null
        || input.getSourceIdentifier().isBlank()) {
      throw new CalendarImportException(getMissingIdentifierMessage());
    }

    validateSource(input);
    List<RawEvent> rawEvents = loadRawEvents(input);
    return buildEvents(rawEvents);
  }

  /**
   * Optional hook for source-specific validation before loading raw events.
   *
   * <p>Subclasses that do not require extra pre-checks can keep this default no-op implementation.
   *
   * @param input the import parameters
   * @throws CalendarImportException if the source is invalid or inaccessible
   */
  protected void validateSource(ImportCalendarInputData input) throws CalendarImportException {
    // Default hook does nothing.
  }

  /**
   * Returns the error message shown when the source identifier is missing or blank.
   *
   * @return user-facing missing-identifier message
   */
  protected abstract String getMissingIdentifierMessage();

  /**
   * Returns the short prefix prepended to source-provided event IDs (for example, {@code "gcal"} or
   * {@code "ics"}).
   *
   * @return ID prefix without a trailing colon
   */
  protected abstract String getIdPrefix();

  /**
   * Loads raw, unnormalized event records from the external calendar source.
   *
   * @param input the validated import parameters
   * @return list of raw event records parsed from the source
   * @throws CalendarImportException if reading or querying the source fails
   */
  protected abstract List<RawEvent> loadRawEvents(ImportCalendarInputData input)
      throws CalendarImportException;

  private List<Event> buildEvents(List<RawEvent> rawEvents) {
    List<Event> events = new ArrayList<>();
    if (rawEvents == null) {
      return events;
    }

    String idPrefix = getIdPrefix();
    for (RawEvent raw : rawEvents) {
      if (raw == null
          || raw.getStart() == null
          || raw.getEnd() == null
          || !raw.getEnd().isAfter(raw.getStart())) {
        continue;
      }

      String id;
      if (raw.getRawId() != null && !raw.getRawId().isBlank()) {
        id = idPrefix + ":" + raw.getRawId();
      } else {
        id = UUID.randomUUID().toString();
      }

      String title;
      if (raw.getTitle() != null && !raw.getTitle().isBlank()) {
        title = raw.getTitle();
      } else {
        title = DEFAULT_TITLE;
      }

      events.add(new Event(id, title, raw.getDescription(), raw.getStart(), raw.getEnd()));
    }
    return events;
  }

  /**
   * Raw event fields extracted by a concrete gateway before shared validation and normalization.
   */
  protected static final class RawEvent {
    private final String rawId;
    private final String title;
    private final String description;
    private final LocalDateTime start;
    private final LocalDateTime end;

    /**
     * Creates a raw event record.
     *
     * @param rawId external event identifier, or null if absent
     * @param title external event title/summary, or null if absent
     * @param description external event description, or null if absent
     * @param start event start date-time, or null if unparseable/missing
     * @param end event end date-time, or null if unparseable/missing
     */
    protected RawEvent(
        String rawId,
        String title,
        String description,
        LocalDateTime start,
        LocalDateTime end) {
      this.rawId = rawId;
      this.title = title;
      this.description = description;
      this.start = start;
      this.end = end;
    }

    /**
     * Returns the raw external event ID.
     *
     * @return the external event ID, or null if absent
     */
    public String getRawId() {
      return rawId;
    }

    /**
     * Returns the raw external event title.
     *
     * @return the event title, or null if absent
     */
    public String getTitle() {
      return title;
    }

    /**
     * Returns the raw external event description.
     *
     * @return the event description, or null if absent
     */
    public String getDescription() {
      return description;
    }

    /**
     * Returns the event start time.
     *
     * @return the start time, or null if missing/unparseable
     */
    public LocalDateTime getStart() {
      return start;
    }

    /**
     * Returns the event end time.
     *
     * @return the end time, or null if missing/unparseable
     */
    public LocalDateTime getEnd() {
      return end;
    }
  }
}
