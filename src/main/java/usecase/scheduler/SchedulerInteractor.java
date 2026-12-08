package usecase.scheduler;

import entity.Event;
import entity.FocusBlock;
import entity.Schedule;
import entity.Task;
import entity.TimeBlock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import usecase.EventDataAccessInterface;
import usecase.ScheduleDataAccessInterface;
import usecase.TaskDataAccessInterface;
import usecase.schedulersettings.SchedulerSettings;
import usecase.schedulersettings.SchedulerSettingsDataAccessInterface;

/**
 * The schedule generator use case (use case 3).
 *
 * <p>It places the student's unfinished tasks into the free time around their events, as focus
 * blocks with breaks in between, and saves the result as the new schedule.
 */
public class SchedulerInteractor implements SchedulerInputBoundary {
  // A focus block will be 20 minutes of length at minimum, unless a task has less than 20min left.
  static final int MIN_BLOCK_MINUTES = 20;
  // Status shown when there is nothing to place: the schedule still holds the events.
  static final String NO_TASKS_MESSAGE =
      "No unfinished tasks to schedule. Showing your events only.";

  // DAO
  private final TaskDataAccessInterface taskDataAccess;
  private final EventDataAccessInterface eventDataAccess;
  private final ScheduleDataAccessInterface scheduleDataAccess;
  private final SchedulerSettingsDataAccessInterface
      settingsDataAccess; // null: the form values are not remembered

  // Presenter
  private final SchedulerOutputBoundary presenter;

  /**
   * Creates an interactor that does not remember the form values.
   *
   * @param taskDataAccess where the tasks are loaded from
   * @param eventDataAccess where the events are loaded from
   * @param scheduleDataAccess where the new schedule is saved
   * @param presenter where results and error messages are sent
   */
  public SchedulerInteractor(
      TaskDataAccessInterface taskDataAccess,
      EventDataAccessInterface eventDataAccess,
      ScheduleDataAccessInterface scheduleDataAccess,
      SchedulerOutputBoundary presenter) {
    this(taskDataAccess, eventDataAccess, scheduleDataAccess, null, presenter);
  }

  /**
   * Creates an interactor that saves the form values of every successful Generate, so they are
   * still there the next time the app opens.
   *
   * @param taskDataAccess where the tasks are loaded from
   * @param eventDataAccess where the events are loaded from
   * @param scheduleDataAccess where the new schedule is saved
   * @param settingsDataAccess where the form values are saved; null to not save them
   * @param presenter where results and error messages are sent
   */
  public SchedulerInteractor(
      TaskDataAccessInterface taskDataAccess,
      EventDataAccessInterface eventDataAccess,
      ScheduleDataAccessInterface scheduleDataAccess,
      SchedulerSettingsDataAccessInterface settingsDataAccess,
      SchedulerOutputBoundary presenter) {

    this.taskDataAccess = taskDataAccess;
    this.eventDataAccess = eventDataAccess;
    this.scheduleDataAccess = scheduleDataAccess;
    this.settingsDataAccess = settingsDataAccess;
    this.presenter = presenter;
  }

  /**
   * Builds a new schedule using a greedy, earliest-fit algorithm.
   *
   * <ol>
   *   <li>Validate the input.
   *   <li>Get every unfinished task. The to-do list order is treated as the priority order.
   *   <li>Create an empty schedule covering whole days.
   *   <li>Treat every event overlapping that range as busy, and add it to the schedule.
   *   <li>For each day, the free gaps are the working window minus every busy interval.
   *   <li>Fill the gaps in time order with focus blocks of at most {@code focusLength} minutes.
   *       After each block, the gap shrinks to start at the block's end plus {@code breakLength}.
   *   <li>Save the schedule, then send the blocks to the presenter.
   * </ol>
   */
  @Override
  public void generateSchedule(SchedulerInputData input) {
    // Step 1: validate
    String error = validate(input);
    if (error != null) {
      presenter.prepareFailView(error);
      return;
    }

    // Step 2: unfinished tasks, in to-do list order (may be empty)
    List<Task> tasksToPlace = getUnfinishedTasks();

    try {
      // Step 3: the schedule covers whole days
      LocalDateTime rangeStart = input.getStartDate().atStartOfDay();
      LocalDateTime rangeEnd =
          input.getStartDate().plusDays(input.getNumberOfDays()).atStartOfDay();
      Schedule schedule =
          new Schedule(
              UUID.randomUUID().toString(),
              rangeStart,
              rangeEnd,
              input.getDayStart(),
              input.getDayEnd());

      // Step 4: events are busy time; add them to the schedule when the entity allows it
      List<Event> busyEvents = new ArrayList<>();
      final int skippedEvents = addEventsToSchedule(schedule, busyEvents);

      // Steps 5 and 6: only when there is something to place
      List<String> unscheduled = new ArrayList<>();
      if (!tasksToPlace.isEmpty()) {
        List<Gap> gaps = buildGaps(input, busyEvents);
        for (Task task : tasksToPlace) {
          int remaining = placeTask(task, gaps, schedule, input);
          if (remaining > 0) {
            unscheduled.add(task.getTitle() + " (" + remaining + " min left)");
          }
        }
      }

      // Step 7: save (this replaces the previous schedule, so old focus blocks disappear),
      // convert, present
      scheduleDataAccess.saveSchedule(schedule);
      // the schedule worked, so remember the values that made it (a failed Generate never gets
      // here)
      if (settingsDataAccess != null) {
        settingsDataAccess.saveSettings(
            new SchedulerSettings(
                input.getStartDate(),
                input.getNumberOfDays(),
                input.getDayStart(),
                input.getDayEnd(),
                input.getFocusLength(),
                input.getBreakLength()));
      }

      List<SchedulerBlockData> blockData = new ArrayList<>();
      int blocksPlaced = 0;
      long minutesPlaced = 0;
      for (TimeBlock block : schedule.getTimeBlocks()) {
        blockData.add(toBlockData(block));
        if (block instanceof FocusBlock) {
          blocksPlaced++;
          minutesPlaced += block.getDurationMinutes();
        }
      }

      String status;
      if (tasksToPlace.isEmpty()) {
        status = NO_TASKS_MESSAGE + skippedEventsSuffix(skippedEvents);
      } else {
        status =
            buildStatusMessage(
                blocksPlaced,
                minutesPlaced,
                input.getNumberOfDays(),
                unscheduled.size(),
                skippedEvents);
      }
      presenter.prepareSuccessView(new SchedulerOutputData(blockData, unscheduled, status));

    } catch (IllegalArgumentException e) {
      // Should not happen with valid input, but never let an entity exception reach the UI
      presenter.prepareFailView("Could not generate schedule: " + e.getMessage());
    }
  }

  /** Step 2 helper: returns every task that is not marked "YES", keeping the to-do list order. */
  private List<Task> getUnfinishedTasks() {
    List<Task> unfinished = new ArrayList<>();
    for (Task task : taskDataAccess.getAllTasks()) {
      if (!task.getCompleted().equals("YES")) {
        unfinished.add(task);
      }
    }
    return unfinished;
  }

  /**
   * Step 4 helper: puts every event that overlaps the schedule's range into {@code busyEvents}, and
   * adds it to the schedule when the entity accepts it.
   *
   * @return how many events were busy but could not be stored (overlapping or sticking out of the
   *     range)
   */
  private int addEventsToSchedule(Schedule schedule, List<Event> busyEvents) {
    int skipped = 0;
    for (Event event : eventDataAccess.getAllEvents()) {
      if (!event.overlaps(schedule.getStart(), schedule.getEnd())) {
        continue; // completely outside the planning range
      }
      busyEvents.add(event);
      try {
        schedule.addTimeBlock(event);
      } catch (IllegalArgumentException e) {
        skipped++; // still busy, just not stored
      }
    }
    return skipped;
  }

  /**
   * Step 6 helper: fills the earliest gaps with focus blocks for one task.
   *
   * <p>Gaps shrink as blocks are placed.
   *
   * @return the minutes of the task that did not fit (0 if all of it fit)
   */
  private int placeTask(Task task, List<Gap> gaps, Schedule schedule, SchedulerInputData input) {
    int remaining = task.getEstimatedMinutes();
    for (Gap gap : gaps) {
      // A gap may hold several blocks of the same task, separated by breaks
      while (remaining > 0) {
        int length =
            (int) Math.min(Math.min(input.getFocusLength(), remaining), gap.lengthMinutes());
        if (length <= 0 || length < Math.min(MIN_BLOCK_MINUTES, remaining)) {
          break; // too small, try the next gap
        }
        LocalDateTime blockStart = gap.start;
        LocalDateTime blockEnd = blockStart.plusMinutes(length);
        FocusBlock block =
            new FocusBlock(
                UUID.randomUUID().toString(),
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                blockStart,
                blockEnd);
        schedule.addTimeBlock(block);

        gap.start = blockEnd.plusMinutes(input.getBreakLength());
        remaining -= length;
      }
      if (remaining == 0) {
        break;
      }
    }
    return remaining;
  }

  /**
   * Builds the note about events that were kept free but not shown.
   *
   * <p>For example " 2 overlapping or out-of-range events were kept free but not shown.", or "" if
   * there are none.
   */
  private String skippedEventsSuffix(int skippedEvents) {
    if (skippedEvents == 0) {
      return "";
    }
    return " "
        + skippedEvents
        + " overlapping or out-of-range event"
        + (skippedEvents == 1 ? " was" : "s were")
        + " kept free but not shown.";
  }

  /**
   * Checks the input to {@link #generateSchedule}.
   *
   * @return an error message, or null if the input is valid
   */
  private String validate(SchedulerInputData input) {
    if (input == null
        || input.getStartDate() == null
        || input.getDayStart() == null
        || input.getDayEnd() == null) {
      return "Please fill in the start date and daily working hours.";
    }
    if (input.getNumberOfDays() < 1) {
      return "Number of days must be at least 1.";
    }
    if (input.getNumberOfDays() > 7) {
      return "Number of days can be at most 7.";
    }
    if (input.getFocusLength() <= 0) {
      return "Focus length must be greater than 0 minutes.";
    }
    if (input.getBreakLength() <= 0) {
      return "Break length must be greater than 0 minutes.";
    }
    if (!input.getDayEnd().isAfter(input.getDayStart())) {
      return "The end of the working day must be after the start.";
    }
    if (input.getNumberOfDays() > 7) {
      return "Number of days can be at most 7 (the calendar shows one week).";
    }
    return null;
  }

  /**
   * Returns the free time: each day's working window minus every event, padded by the break length
   * on both sides.
   */
  private List<Gap> buildGaps(SchedulerInputData input, List<Event> busyEvents) {
    // Padded busy intervals, sorted by start time
    List<LocalDateTime[]> busy = new ArrayList<>();
    for (Event event : busyEvents) {
      busy.add(
          new LocalDateTime[] {
            event.getStart().minusMinutes(input.getBreakLength()),
            event.getEnd().plusMinutes(input.getBreakLength())
          });
    }

    // Sort the list based the starting time of the events
    busy.sort(
        new Comparator<LocalDateTime[]>() {
          @Override
          public int compare(LocalDateTime[] a, LocalDateTime[] b) {
            return a[0].compareTo(b[0]);
          }
        });

    // Build the gaps
    List<Gap> gaps = new ArrayList<>();
    for (int day = 0; day < input.getNumberOfDays(); day++) {
      LocalDate date = input.getStartDate().plusDays(day);
      LocalDateTime windowStart = date.atTime(input.getDayStart());
      LocalDateTime windowEnd = date.atTime(input.getDayEnd());

      // Sweep through the busy intervals, cutting them out of the window
      LocalDateTime cursor = windowStart;
      for (LocalDateTime[] interval : busy) {

        // interval[0]: start time,
        // interval[1]: end time

        // If the starting time of the interval is not before, or the end time is not after.
        // Determines if the gap belongs to a day

        // !(interval[0].isBefore(windowEnd) && interval[1].isAfter(cursor))
        if (!interval[0].isBefore(windowEnd) || !interval[1].isAfter(cursor)) {
          continue; // ends before the cursor or starts after the window
        }
        if (interval[0].isAfter(cursor)) {
          gaps.add(new Gap(cursor, interval[0]));
        }
        // Note that this case is commented out because the condition will always evaluate to true,
        // and it is kept for clarity
        //                if (interval[1].isAfter(cursor)) {
        //                    cursor = interval[1];
        //                }
        cursor = interval[1];
      }
      if (cursor.isBefore(windowEnd)) {
        gaps.add(new Gap(cursor, windowEnd));
      }
    }
    return gaps;
  }

  /** Copies one block into a SchedulerBlockData for the presenter. */
  private SchedulerBlockData toBlockData(TimeBlock block) {
    String taskId = null;
    if (block instanceof FocusBlock) {
      taskId = ((FocusBlock) block).getTaskId();
    }
    return new SchedulerBlockData(
        block.getId(),
        block.getTitle(),
        block.getDescription(),
        block.getStart(),
        block.getEnd(),
        block.isFixed(),
        taskId);
  }

  /**
   * Builds the summary shown after a successful Generate, e.g. "Scheduled 7 focus blocks (5 h 30
   * min) over 3 days."
   */
  private String buildStatusMessage(
      int blocksPlaced, long minutesPlaced, int days, int unscheduledCount, int skippedEvents) {
    StringBuilder message = new StringBuilder();
    message
        .append("Scheduled ")
        .append(blocksPlaced)
        .append(" focus block")
        .append(blocksPlaced == 1 ? "" : "s")
        .append(" (")
        .append(minutesPlaced / 60)
        .append(" h ")
        .append(minutesPlaced % 60)
        .append(" min) over ")
        .append(days)
        .append(" day")
        .append(days == 1 ? "" : "s")
        .append(".");
    if (unscheduledCount > 0) {
      message
          .append(" ")
          .append(unscheduledCount)
          .append(" task")
          .append(unscheduledCount == 1 ? " does" : "s do")
          .append(" not fully fit.");
    }

    // Modified accordingly with the modification of generateSchedule()
    //        if (skippedEvents > 0) {
    //            message.append(" ").append(skippedEvents).append(" overlapping or out-of-range
    // event")
    //                    .append(skippedEvents == 1 ? " was" : "s were")
    //                    .append(" kept free but not shown.");
    //        }

    message.append(skippedEventsSuffix(skippedEvents));

    return message.toString();
  }

  /** A free interval [start, end) that shrinks from the front as blocks are placed in it. */
  private static class Gap {
    private LocalDateTime start;
    private final LocalDateTime end;

    Gap(LocalDateTime start, LocalDateTime end) {
      this.start = start;
      this.end = end;
    }

    long lengthMinutes() {
      return Duration.between(start, end).toMinutes();
    }
  }
}
