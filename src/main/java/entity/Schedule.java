package entity;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A study plan covering a date range, holding the events and focus blocks inside it.
 *
 * <p>The blocks are kept sorted by start time. Every add goes through {@link #addTimeBlock}, which
 * rejects overlaps and makes sure every focus block has a break before and after it.
 */
public class Schedule {

  private final List<TimeBlock> timeBlocks;
  private final String id;
  private final LocalDateTime start;
  private final LocalDateTime end;
  private final LocalTime dayStart; // the time each day begins, e.g. 09:00
  private final LocalTime dayEnd; // the time each day ends, e.g. 21:00

  public static final LocalTime DEFAULT_DAY_START = LocalTime.of(9, 0);
  public static final LocalTime DEFAULT_DAY_END = LocalTime.of(21, 0);

  /**
   * Creates an empty schedule using the default day of 9:00 to 21:00.
   *
   * @param id unique id of the schedule
   * @param start the first moment the schedule covers
   * @param end the last moment the schedule covers; must be after {@code start}
   * @throws IllegalArgumentException if a value is missing or the times are invalid
   */
  public Schedule(String id, LocalDateTime start, LocalDateTime end) {
    this(id, start, end, DEFAULT_DAY_START, DEFAULT_DAY_END);
  }

  /**
   * Creates an empty schedule with custom daily start and end times.
   *
   * @param id unique id of the schedule
   * @param start the first moment the schedule covers
   * @param end the last moment the schedule covers; must be after {@code start}
   * @param dayStart the time each day begins, e.g. 09:00
   * @param dayEnd the time each day ends, e.g. 21:00; must be after {@code dayStart}
   * @throws IllegalArgumentException if a value is missing or the times are invalid
   */
  public Schedule(
      String id, LocalDateTime start, LocalDateTime end, LocalTime dayStart, LocalTime dayEnd) {
    if (id == null) {
      throw new IllegalArgumentException("Block id is required");
    }
    if (start == null || end == null) {
      throw new IllegalArgumentException("Start and end times are required");
    }
    if (!end.isAfter(start)) {
      throw new IllegalArgumentException("End time must be after start time");
    }

    if (dayStart == null || dayEnd == null || !dayEnd.isAfter(dayStart)) {
      throw new IllegalArgumentException("Day end time must be after day start time");
    }

    this.id = id;
    this.dayStart = dayStart;
    this.dayEnd = dayEnd;
    this.start = start;
    this.end = end;
    this.timeBlocks = new ArrayList<>();
  }

  /**
   * Adds an event. Kept so older code that calls this method still works.
   *
   * @param timeBlock the event to add
   * @throws IllegalArgumentException if the event does not fit (see {@link #addTimeBlock})
   */
  public void addEvent(Event timeBlock) {
    addTimeBlock(timeBlock);
  }

  /**
   * Adds a focus block. Kept so older code that calls this method still works.
   *
   * @param focusBlock the focus block to add
   * @throws IllegalArgumentException if the block does not fit (see {@link #addTimeBlock})
   */
  public void addFocusBlock(FocusBlock focusBlock) {
    addTimeBlock(focusBlock);
  }

  /**
   * Adds an event or focus block, keeping the list sorted by start time.
   *
   * @param timeBlock the block to add
   * @throws IllegalArgumentException if the block is outside the schedule's range, is not an Event
   *     or FocusBlock, overlaps another block, or touches a focus block with no break in between
   */
  public void addTimeBlock(TimeBlock timeBlock) {
    if (timeBlock.getStart().isBefore(start) || timeBlock.getEnd().isAfter(end)) {
      throw new IllegalArgumentException("Time block is outside the schedule's range");
    }
    if (!(timeBlock instanceof Event) && !(timeBlock instanceof FocusBlock)) {
      throw new IllegalArgumentException(
          "Invalid time block type, must be either Event or FocusBlock");
    }
    for (TimeBlock existing : timeBlocks) {
      if (timeBlock.overlaps(existing)) {
        throw new IllegalArgumentException(
            "The argument has time conflict with other timeblocks within the schedule");
      }
      if (needsBreakBetween(timeBlock, existing) && touches(timeBlock, existing)) {
        throw new IllegalArgumentException("A focus block needs a break before and after it");
      }
    }
    insertInTimeOrder(timeBlock);
  }

  // Two events may be back to back (e.g. two lectures); anything next to a focus block needs a
  // break.
  private static boolean needsBreakBetween(TimeBlock a, TimeBlock b) {
    return a instanceof FocusBlock || b instanceof FocusBlock;
  }

  // True if one block ends exactly when the other starts
  private static boolean touches(TimeBlock a, TimeBlock b) {
    return a.getEnd().equals(b.getStart()) || b.getEnd().equals(a.getStart());
  }

  // Keeps timeBlocks sorted by start time
  private void insertInTimeOrder(TimeBlock timeBlock) {
    int index = 0;
    while (index < timeBlocks.size()
        && !timeBlocks.get(index).getStart().isAfter(timeBlock.getStart())) {
      index++;
    }
    timeBlocks.add(index, timeBlock);
  }

  /**
   * Removes the block with the given id.
   *
   * @param blockId id of the block to remove
   * @return true if a block was removed, false if no block has that id
   */
  public boolean removeTimeBlock(String blockId) {
    for (TimeBlock currTimeBlock : timeBlocks) {
      if (currTimeBlock.getId().equals(blockId)) {
        timeBlocks.remove(currTimeBlock);
        return true;
      }
    }
    return false;
  }

  /**
   * Swaps an existing block for an updated one, for example after {@link FocusBlock#movedTo}.
   *
   * <p>If the updated block does not fit, the old block is put back where it was and the exception
   * is rethrown, so the schedule is never left half-changed.
   *
   * @param blockId id of the block to replace
   * @param updated the new version of the block
   * @throws IllegalArgumentException if no block has that id, or the updated block does not fit
   */
  public void replaceTimeBlock(String blockId, TimeBlock updated) {
    // Find the index of the block with the matching id
    int oldIndex = -1;
    for (int i = 0; i < timeBlocks.size(); i++) {
      if (timeBlocks.get(i).getId().equals(blockId)) {
        oldIndex = i;
        break;
      }
    }
    if (oldIndex == -1) {
      throw new IllegalArgumentException("No block with id " + blockId);
    }

    // Take the old block out so it doesn't count as a conflict with the updated one
    TimeBlock old = timeBlocks.remove(oldIndex);
    try {
      addTimeBlock(updated);
    } catch (IllegalArgumentException e) {
      // The updated block didn't fit, so put the old one back exactly where it was
      timeBlocks.add(oldIndex, old);
      throw e;
    }
  }

  /**
   * Checks whether nothing in the schedule overlaps the given time range.
   *
   * <p>Back-to-back blocks are allowed, so a block ending exactly at {@code from} does not count.
   *
   * @param from start of the range
   * @param to end of the range
   * @return true if the range is free
   */
  public boolean isFree(LocalDateTime from, LocalDateTime to) {
    for (TimeBlock b : timeBlocks) {
      if (b.overlaps(from, to)) {
        return false;
      }
    }
    return true;
  }

  // getters
  public String getId() {
    return id;
  }

  public LocalDateTime getStart() {
    return start;
  }

  public LocalDateTime getEnd() {
    return end;
  }

  public LocalTime getDayStart() {
    return dayStart;
  }

  public LocalTime getDayEnd() {
    return dayEnd;
  }

  /**
   * Returns a read-only view of the blocks, so callers can't skip the conflict checks.
   *
   * @return the blocks, sorted by start time
   */
  public List<TimeBlock> getTimeBlocks() {
    return Collections.unmodifiableList(timeBlocks);
  }
}
