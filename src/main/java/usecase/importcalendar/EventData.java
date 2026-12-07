package usecase.importcalendar;

import java.time.LocalDateTime;

/** A plain copy of an imported Event, used to send event details to the presenter and view. */
public class EventData {
  private final String id;
  private final String title;
  private final String description;
  private final LocalDateTime start;
  private final LocalDateTime end;

  /**
   * Creates the copy.
   *
   * @param id the event's id
   * @param title the event's title
   * @param description the event's details
   * @param start when the event begins
   * @param end when the event ends
   */
  public EventData(
      String id, String title, String description, LocalDateTime start, LocalDateTime end) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.start = start;
    this.end = end;
  }

  // getters
  public String getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public LocalDateTime getStart() {
    return start;
  }

  public LocalDateTime getEnd() {
    return end;
  }
}
