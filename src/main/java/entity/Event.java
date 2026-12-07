package entity;

import java.time.LocalDateTime;

/**
 * A fixed commitment, such as a lecture or a shift, that the scheduler has to plan around.
 *
 * <p>Events usually come from an imported calendar. They are "fixed", so the scheduler never moves
 * them, but the student can still edit them in use case 4.
 */
public class Event extends TimeBlock {

  /**
   * Creates an event.
   *
   * @param id unique id of the event
   * @param title name shown on the calendar
   * @param description optional details; null is stored as ""
   * @param start when the event begins
   * @param end when the event ends; must be after {@code start}
   * @throws IllegalArgumentException if a required value is missing or the times are invalid
   */
  public Event(
      String id, String title, String description, LocalDateTime start, LocalDateTime end) {
    super(id, title, description, start, end);
  }

  @Override
  public boolean isFixed() {
    return true;
  }
}
