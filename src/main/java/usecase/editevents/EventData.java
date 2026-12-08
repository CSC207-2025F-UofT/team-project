package usecase.editevents;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * A plain copy of an Event or FocusBlock, used to send block details to the presenter and view.
 *
 * <p>The outer layers get this copy instead of the entity itself, which keeps them loosely coupled
 * to the entities.
 */
public class EventData {
  private final String id; // kept so the view can send it back for edit/delete
  private final String title;
  private final String description; // "" if none
  private final LocalTime time; // start time
  private final DayOfWeek weekday;
  private final int durationMinutes;
  private final boolean fixed; // true for an Event, false for a FocusBlock

  /**
   * Creates the copy.
   *
   * @param id the block's id, kept so the view can send it back for editing
   * @param title the block's title
   * @param description details, or "" if none
   * @param time the start time
   * @param weekday the day of the week
   * @param durationMinutes the length in minutes
   * @param fixed true for an Event, false for a FocusBlock
   */
  public EventData(
      String id,
      String title,
      String description,
      LocalTime time,
      DayOfWeek weekday,
      int durationMinutes,
      boolean fixed) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.time = time;
    this.weekday = weekday;
    this.durationMinutes = durationMinutes;
    this.fixed = fixed;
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

  public LocalTime getTime() {
    return time;
  }

  public DayOfWeek getWeekday() {
    return weekday;
  }

  public int getDurationMinutes() {
    return durationMinutes;
  }

  public boolean isFixed() {
    return fixed;
  }
}
