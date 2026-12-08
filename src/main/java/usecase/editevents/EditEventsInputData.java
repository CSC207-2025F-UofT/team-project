package usecase.editevents;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** The new details of a block, as typed by the student in the event editor. */
public class EditEventsInputData {
  private final String eventId;
  private final String title;
  private final String description;
  private final LocalTime time;
  private final DayOfWeek weekday;
  private final int durationMinutes;

  /**
   * Creates the input data.
   *
   * @param eventId id of the block being viewed or edited
   * @param title the new title
   * @param description the new details; may be ""
   * @param time the new start time
   * @param weekday the new day of the week
   * @param durationMinutes the new length in minutes
   */
  public EditEventsInputData(
      String eventId,
      String title,
      String description,
      LocalTime time,
      DayOfWeek weekday,
      int durationMinutes) {
    this.eventId = eventId;
    this.title = title;
    this.description = description; // can be "" if user didn't input any description
    this.time = time; // start time of the event
    this.weekday = weekday;
    this.durationMinutes = durationMinutes;
  }

  // getters
  public String getEventId() {
    return eventId;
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
}
