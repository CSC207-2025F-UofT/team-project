package interfaceadapters.importcalendar;

/** One row in the imported events table, with every value already turned into display text. */
public class EventRow {
  private final String eventId;
  private final String title;
  private final String description;
  private final String startTime;
  private final String endTime;
  private final String duration;

  /**
   * Creates a row.
   *
   * @param eventId the event's id
   * @param title the event's title
   * @param description the event's details
   * @param startTime the start, ready to display, e.g. "2026-12-07 09:00"
   * @param endTime the end, ready to display
   * @param duration the length, ready to display, e.g. "1 h 30 min"
   */
  public EventRow(
      String eventId,
      String title,
      String description,
      String startTime,
      String endTime,
      String duration) {
    this.eventId = eventId;
    this.title = title;
    this.description = description;
    this.startTime = startTime;
    this.endTime = endTime;
    this.duration = duration;
  }

  public String getEventId() {
    return eventId;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public String getStartTime() {
    return startTime;
  }

  public String getEndTime() {
    return endTime;
  }

  public String getDuration() {
    return duration;
  }
}
