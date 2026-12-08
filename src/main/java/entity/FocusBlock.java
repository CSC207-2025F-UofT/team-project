package entity;

import java.time.LocalDateTime;

/**
 * A study session for one task, placed on the calendar by the scheduler.
 *
 * <p>Unlike an Event, a focus block is not fixed: the scheduler creates it, and the student can
 * move it to a new time in use case 4.
 */
public class FocusBlock extends TimeBlock {

  private final String taskId; // which Task this session is for

  /**
   * Creates a focus block.
   *
   * @param id unique id of the block
   * @param taskId id of the task this session is for; must not be null
   * @param title name shown on the calendar
   * @param description optional details; null is stored as ""
   * @param start when the session begins
   * @param end when the session ends; must be after {@code start}
   * @throws IllegalArgumentException if {@code taskId} is null or the times are invalid
   */
  public FocusBlock(
      String id,
      String taskId,
      String title,
      String description,
      LocalDateTime start,
      LocalDateTime end) {
    super(id, title, description, start, end);
    if (taskId == null) {
      throw new IllegalArgumentException("A focus block must belong to a task");
    }
    this.taskId = taskId;
  }

  @Override
  public boolean isFixed() {
    return false;
  }

  /**
   * Returns a copy of this block that starts at a new time and keeps the same length.
   *
   * <p>Used in use case 4 when the student drags a block to a new time. The original block is not
   * changed, because blocks are immutable.
   *
   * @param newStart the new start time
   * @return a new focus block with the same id, task, title and length
   */
  public FocusBlock movedTo(LocalDateTime newStart) {
    LocalDateTime newEnd = newStart.plusMinutes(getDurationMinutes());
    return new FocusBlock(getId(), taskId, getTitle(), getDescription(), newStart, newEnd);
  }

  // getters
  public String getTaskId() {
    return taskId;
  }
}
