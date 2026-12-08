package usecase.editevents;

import entity.Event;
import entity.FocusBlock;
import entity.Schedule;
import entity.Task;
import entity.TimeBlock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import usecase.EventDataAccessInterface;
import usecase.ScheduleDataAccessInterface;
import usecase.TaskDataAccessInterface;

/**
 * The view and edit schedule use case (use case 4).
 *
 * <p>It shows the generated schedule, and lets the student change a block's title, day, time or
 * length. An edit that would overlap another block, start before the day starts, end after the
 * day ends, or run past midnight is rejected and the schedule is left unchanged.
 *
 * <p>A saved edit also updates the rest of the app, so it survives the next Generate:
 *
 * <ul>
 *   <li>an edited event is saved to the event storage, which Generate plans around;
 *   <li>an edited focus block's title and description are copied to its task and to every other
 *       focus block of that task. Its time and length do not change the task's estimate.
 * </ul>
 */
public class EditEventsInteractor implements EditEventsInputBoundary {
  private static final String NO_SCHEDULE = "There is no schedule to edit yet";
  private static final String EVENT_NOT_FOUND = "That event no longer exists";
  private static final String TITLE_REQUIRED = "Title cannot be empty";
  private static final String DURATION_INVALID = "Duration must be greater than 0 minutes";
  private static final String TIME_REQUIRED = "Start time and weekday are required";
  private static final String CROSSES_MIDNIGHT = "A block cannot run past midnight";
  private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

  private final EditEventsOutputBoundary presenter;
  private final ScheduleDataAccessInterface eventStorage;
  private final EventDataAccessInterface calendarEvents; // null: event edits stay in the schedule
  private final TaskDataAccessInterface tasks; // null: focus block edits do not reach the tasks

  /**
   * Creates the interactor.
   *
   * @param presenter where results and error messages are sent
   * @param eventStorage where the schedule is loaded from and saved to
   */
  public EditEventsInteractor(
      EditEventsOutputBoundary presenter, ScheduleDataAccessInterface eventStorage) {
    this(presenter, eventStorage, null, null);
  }

  /**
   * Creates the interactor that also keeps the events and tasks in step with the edits.
   *
   * @param presenter where results and error messages are sent
   * @param eventStorage where the schedule is loaded from and saved to
   * @param calendarEvents the imported events; an edited event is saved here
   * @param tasks the to-do list; a renamed focus block renames its task here
   */
  public EditEventsInteractor(
      EditEventsOutputBoundary presenter,
      ScheduleDataAccessInterface eventStorage,
      EventDataAccessInterface calendarEvents,
      TaskDataAccessInterface tasks) {
    this.presenter = presenter;
    this.eventStorage = eventStorage;
    this.calendarEvents = calendarEvents;
    this.tasks = tasks;
  }

  // use case methods

  @Override
  public void viewSchedule() {
    Schedule schedule = eventStorage.getSchedule();
    if (schedule == null) {
      presenter.prepareFailView(NO_SCHEDULE);
      return;
    }
    presenter.prepareSuccessView(output(null, schedule));
  }

  @Override
  public void viewEvent(EditEventsInputData input) {
    Schedule schedule = eventStorage.getSchedule();
    if (schedule == null) {
      presenter.prepareFailView(NO_SCHEDULE);
      return;
    }
    TimeBlock block = findBlock(schedule, input.getEventId());
    if (block == null) {
      presenter.prepareFailView(EVENT_NOT_FOUND);
      return;
    }
    presenter.prepareSuccessView(output(toEventData(block), schedule));
  }

  @Override
  public void editEvent(EditEventsInputData input) {
    Schedule schedule = eventStorage.getSchedule();
    if (schedule == null) {
      presenter.prepareFailView(NO_SCHEDULE);
      return;
    }
    TimeBlock old = findBlock(schedule, input.getEventId());
    if (old == null) {
      presenter.prepareFailView(EVENT_NOT_FOUND);
      return;
    }
    String error = validate(input);
    if (error != null) {
      presenter.prepareFailView(error);
      return;
    }

    TimeBlock updated;
    try {
      updated = buildUpdatedBlock(schedule, old, input);
      if (updated.getStart().isBefore(schedule.getStart())
          || updated.getEnd().isAfter(schedule.getEnd())) {
        presenter.prepareFailView(outsideRangeMessage(schedule));
        return;
      }
      String dayError = checkInsideDay(schedule, updated);
      if (dayError != null) {
        presenter.prepareFailView(dayError);
        return;
      }
      // puts the old block back by itself if the updated one conflicts with another block
      schedule.replaceTimeBlock(old.getId(), updated);
    } catch (IllegalArgumentException invalid) {
      presenter.prepareFailView(invalid.getMessage());
      return;
    }

    if (updated instanceof FocusBlock) {
      copyToTask(schedule, (FocusBlock) updated);
    }
    eventStorage.saveSchedule(schedule);
    if (updated instanceof Event && calendarEvents != null) {
      calendarEvents.saveEvent((Event) updated); // replaces the stored event with the same id
    }
    presenter.prepareSuccessView(output(toEventData(updated), schedule));
  }

  // helper functions

  // The block must start and end on the same day, between the schedule's day start and day end.
  // Returns an error message, or null if it fits.
  private String checkInsideDay(Schedule schedule, TimeBlock block) {
    if (!block.getEnd().toLocalDate().equals(block.getStart().toLocalDate())) {
      return CROSSES_MIDNIGHT;
    }
    LocalTime start = block.getStart().toLocalTime();
    LocalTime end = block.getEnd().toLocalTime();
    if (start.isBefore(schedule.getDayStart()) || end.isAfter(schedule.getDayEnd())) {
      return "A block must be between "
          + schedule.getDayStart().format(CLOCK)
          + " and "
          + schedule.getDayEnd().format(CLOCK)
          + ", the schedule's day";
    }
    return null;
  }

  // Gives the focus block's task, and every other focus block of that task, the block's new title
  // and description. Times are not touched, so the other blocks always still fit.
  private void copyToTask(Schedule schedule, FocusBlock edited) {
    for (TimeBlock block : new ArrayList<>(schedule.getTimeBlocks())) {
      if (block instanceof FocusBlock
          && !block.getId().equals(edited.getId())
          && ((FocusBlock) block).getTaskId().equals(edited.getTaskId())) {
        schedule.replaceTimeBlock(
            block.getId(),
            new FocusBlock(
                block.getId(),
                edited.getTaskId(),
                edited.getTitle(),
                edited.getDescription(),
                block.getStart(),
                block.getEnd()));
      }
    }
    if (tasks == null) {
      return;
    }
    Task task = tasks.getTask(edited.getTaskId());
    if (task != null) { // null if the task was deleted from the to-do list since Generate
      tasks.saveTask(
          new Task(
              task.getId(),
              edited.getTitle(),
              task.getEstimatedMinutes(), // the estimate never changes from here
              edited.getDescription(),
              task.getCompleted()));
    }
  }

  /**
   * Finds the block with the given id.
   *
   * @return the block, or null if the schedule has no block with this id
   */
  private TimeBlock findBlock(Schedule schedule, String eventId) {
    for (TimeBlock block : schedule.getTimeBlocks()) {
      if (block.getId().equals(eventId)) {
        return block;
      }
    }
    return null;
  }

  /**
   * Checks the student's input.
   *
   * @return an error message, or null if the input is fine
   */
  private String validate(EditEventsInputData input) {
    if (input.getTitle() == null || input.getTitle().isBlank()) {
      return TITLE_REQUIRED;
    }
    if (input.getTime() == null || input.getWeekday() == null) {
      return TIME_REQUIRED;
    }
    if (input.getDurationMinutes() <= 0) {
      return DURATION_INVALID;
    }
    return null;
  }

  /**
   * Builds the edited copy of {@code old}, keeping its id and type.
   *
   * <p>An Event stays an Event and a FocusBlock stays a FocusBlock. The input has a weekday but no
   * date, so the weekday is looked up in the schedule's own 7-day week that holds the old block.
   * Weeks are counted from the schedule's start date (which may be any day, e.g. a Sunday), not
   * from Monday, so the new date stays inside the schedule's range.
   */
  private TimeBlock buildUpdatedBlock(Schedule schedule, TimeBlock old, EditEventsInputData input) {
    LocalDate scheduleStart = schedule.getStart().toLocalDate();
    LocalDate oldDate = old.getStart().toLocalDate();
    long weeksIn = ChronoUnit.DAYS.between(scheduleStart, oldDate) / 7;
    LocalDate weekStart = scheduleStart.plusWeeks(weeksIn);
    int daysAhead = (input.getWeekday().getValue() - weekStart.getDayOfWeek().getValue() + 7) % 7;
    LocalDate newDate = weekStart.plusDays(daysAhead);

    LocalDateTime start = LocalDateTime.of(newDate, input.getTime());
    LocalDateTime end = start.plusMinutes(input.getDurationMinutes());
    String title = input.getTitle().strip();

    if (old instanceof FocusBlock) {
      String taskId = ((FocusBlock) old).getTaskId();
      return new FocusBlock(old.getId(), taskId, title, input.getDescription(), start, end);
    }
    return new Event(old.getId(), title, input.getDescription(), start, end);
  }

  /**
   * Builds the error shown when an edit moves a block outside the schedule.
   *
   * <p>For example: "That day is outside the schedule, which runs from Sunday Dec 6 to Saturday Dec
   * 12."
   */
  private String outsideRangeMessage(Schedule schedule) {
    DateTimeFormatter format = DateTimeFormatter.ofPattern("EEEE MMM d", Locale.ENGLISH);
    LocalDate first = schedule.getStart().toLocalDate();
    LocalDate last = schedule.getEnd().minusNanos(1).toLocalDate();
    return "That day is outside the schedule, which runs from "
        + first.format(format)
        + " to "
        + last.format(format)
        + ".";
  }

  /** Packs the given event and every block in the schedule, in time order, into output data. */
  private EditEventsOutputData output(EventData event, Schedule schedule) {
    return new EditEventsOutputData(
        event, allEvents(schedule), schedule.getDayStart(), schedule.getDayEnd());
  }

  private List<EventData> allEvents(Schedule schedule) {
    List<EventData> events = new ArrayList<>();
    for (TimeBlock block : schedule.getTimeBlocks()) {
      events.add(toEventData(block));
    }
    return events;
  }

  private EventData toEventData(TimeBlock block) {
    return new EventData(
        block.getId(),
        block.getTitle(),
        block.getDescription(),
        block.getStart().toLocalTime(),
        block.getStart().getDayOfWeek(),
        (int) block.getDurationMinutes(),
        block.isFixed());
  }
}
