package usecase.editevents;

import entity.Event;
import entity.FocusBlock;
import entity.Schedule;
import entity.TimeBlock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import usecase.ScheduleDataAccessInterface;

/**
 * The view and edit schedule use case (use case 4).
 *
 * <p>It shows the generated schedule, and lets the student change a block's title, day, time or
 * length. An edit that would overlap another block is rejected and the schedule is left unchanged.
 */
public class EditEventsInteractor implements EditEventsInputBoundary {
  private static final String NO_SCHEDULE = "There is no schedule to edit yet";
  private static final String EVENT_NOT_FOUND = "That event no longer exists";
  private static final String TITLE_REQUIRED = "Title cannot be empty";
  private static final String DURATION_INVALID = "Duration must be greater than 0 minutes";
  private static final String TIME_REQUIRED = "Start time and weekday are required";

  private final EditEventsOutputBoundary presenter;
  private final ScheduleDataAccessInterface eventStorage;

  /**
   * Creates the interactor.
   *
   * @param presenter where results and error messages are sent
   * @param eventStorage where the schedule is loaded from and saved to
   */
  public EditEventsInteractor(
      EditEventsOutputBoundary presenter, ScheduleDataAccessInterface eventStorage) {
    this.presenter = presenter;
    this.eventStorage = eventStorage;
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
      // puts the old block back by itself if the updated one conflicts with another block
      schedule.replaceTimeBlock(old.getId(), updated);
    } catch (IllegalArgumentException invalid) {
      presenter.prepareFailView(invalid.getMessage());
      return;
    }

    eventStorage.saveSchedule(schedule);
    presenter.prepareSuccessView(output(toEventData(updated), schedule));
  }

  // helper functions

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
