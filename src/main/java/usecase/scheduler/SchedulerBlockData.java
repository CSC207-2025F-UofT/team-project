package usecase.scheduler;

import java.time.LocalDateTime;

/**
 * A plain copy of one TimeBlock (Event or FocusBlock), used to send the schedule to the presenter
 * and view.
 *
 * <p>Same idea as TaskData (use case 1) and EventData (use case 2): no entities leave the use case.
 */
public class SchedulerBlockData {
  private final String id;
  private final String title;
  private final String description;
  private final LocalDateTime start;
  private final LocalDateTime end;
  private final boolean fixed; // true = imported Event, false = generated FocusBlock
  private final String taskId; // null for Events

  /**
   * Creates the copy.
   *
   * @param id the block's id
   * @param title the block's title
   * @param description the block's details
   * @param start when the block begins
   * @param end when the block ends
   * @param fixed true for an imported Event, false for a generated FocusBlock
   * @param taskId the task a focus block is for, or null for an Event
   */
  public SchedulerBlockData(
      String id,
      String title,
      String description,
      LocalDateTime start,
      LocalDateTime end,
      boolean fixed,
      String taskId) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.start = start;
    this.end = end;
    this.fixed = fixed;
    this.taskId = taskId;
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

  public boolean isFixed() {
    return fixed;
  }

  public String getTaskId() {
    return taskId;
  }
}
