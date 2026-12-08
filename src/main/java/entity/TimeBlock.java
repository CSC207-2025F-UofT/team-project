package entity;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * A block of time on the calendar with a title and start and end times.
 *
 * <p>This is the shared parent of {@link Event} (fixed commitments) and {@link FocusBlock} (study
 * sessions made by the scheduler). Blocks are immutable.
 */
public abstract class TimeBlock {

  private final String id;
  private final String title;
  private final String description; // "" if none
  private final LocalDateTime start;
  private final LocalDateTime end;

  /**
   * Checks and stores the shared fields. Only subclasses can call this.
   *
   * @param id unique id of the block
   * @param title name shown on the calendar; must not be null
   * @param description optional details; null is stored as ""
   * @param start when the block begins
   * @param end when the block ends; must be after {@code start}
   * @throws IllegalArgumentException if a required value is missing or the times are invalid
   */
  protected TimeBlock(
      String id, String title, String description, LocalDateTime start, LocalDateTime end) {
    if (id == null) {
      throw new IllegalArgumentException("Block id is required");
    }
    if (title == null) {
      throw new IllegalArgumentException("Title cannot be empty");
    }
    if (start == null || end == null) {
      throw new IllegalArgumentException("Start and end times are required");
    }
    if (!end.isAfter(start)) {
      throw new IllegalArgumentException("End time must be after start time");
    }

    this.id = id;
    this.title = title;
    this.start = start;
    this.end = end;
    if (description == null) {
      this.description = "";
    } else {
      this.description = description.strip();
    }
  }

  /**
   * Tells the scheduler whether it has to plan around this block.
   *
   * <p>Events are fixed (true). Focus blocks made by the scheduler are not (false). The student can
   * still edit either type in use case 4.
   *
   * @return true if this block is a fixed commitment
   */
  public abstract boolean isFixed();

  /**
   * Checks whether this block overlaps the given time range.
   *
   * <p>Back-to-back blocks (one ending exactly when the other starts) do not overlap.
   *
   * @param otherStart start of the range
   * @param otherEnd end of the range
   * @return true if they share any time
   */
  public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
    return start.isBefore(otherEnd) && otherStart.isBefore(end);
  }

  /**
   * Checks whether this block and another block overlap.
   *
   * @param other the block to compare with
   * @return true if they share any time
   */
  public boolean overlaps(TimeBlock other) {
    return overlaps(other.getStart(), other.getEnd());
  }

  /**
   * Checks whether this block ends at or before the other one starts.
   *
   * @param other the block to compare with
   * @return true if this block finishes no later than {@code other} begins
   */
  public boolean isBeforeUnstrict(TimeBlock other) {
    return !end.isAfter(other.getStart());
  }

  /**
   * Checks whether this block starts at or after the other one ends.
   *
   * @param other the block to compare with
   * @return true if this block begins no earlier than {@code other} finishes
   */
  public boolean isAfterUnstrict(TimeBlock other) {
    return !start.isBefore(other.getEnd());
  }

  /**
   * Checks whether this block ends strictly before the other one starts.
   *
   * @param other the block to compare with
   * @return true if there is a gap between this block's end and {@code other}'s start
   */
  public boolean isBefore(TimeBlock other) {
    return end.isBefore(other.getStart());
  }

  /**
   * Checks whether this block starts strictly after the other one ends.
   *
   * @param other the block to compare with
   * @return true if there is a gap between {@code other}'s end and this block's start
   */
  public boolean isAfter(TimeBlock other) {
    return start.isAfter(other.getEnd());
  }

  /**
   * Returns the length of this block in minutes.
   *
   * @return minutes from start to end (a long, which is like an int but holds bigger numbers)
   */
  public long getDurationMinutes() {
    return Duration.between(start, end).toMinutes();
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
