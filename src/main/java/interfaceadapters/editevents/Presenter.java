package interfaceadapters.editevents;

import interfaceadapters.ViewModel;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import usecase.editevents.EditEventsOutputBoundary;
import usecase.editevents.EditEventsOutputData;
import usecase.editevents.EventData;

/**
 * Turns the view and edit schedule use case's results into what the calendar screen shows, and puts
 * it in the view model.
 */
public class Presenter implements EditEventsOutputBoundary {

  private final ViewModel<CalenderState> viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the view model of the calendar screen
   */
  public Presenter(ViewModel<CalenderState> viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(EditEventsOutputData output) {
    List<CalenderState.BlockRow> blocks = new ArrayList<>();
    for (EventData b : output.getAllEvents()) {
      blocks.add(
          new CalenderState.BlockRow(
              b.getId(),
              b.getTitle(),
              b.getWeekday().getValue(),
              b.getTime().getHour() * 60 + b.getTime().getMinute(),
              b.getDurationMinutes(),
              formatTime(b.getTime()),
              b.isFixed()));
    }

    int dayStartMinute = output.getDayStart().getHour() * 60 + output.getDayStart().getMinute();
    int dayEndMinute = output.getDayEnd().getHour() * 60 + output.getDayEnd().getMinute();

    EventData e = output.getEvent();
    if (e == null) {
      // only the schedule was viewed, so keep showing whichever event was selected before
      CalenderState old = viewModel.getState();
      viewModel.setState(
          new CalenderState(
              old.getEventId(),
              old.getTitle(),
              old.getDescription(),
              old.getWeekdayLabel(),
              old.getTimeLabel(),
              old.getDurationLabel(),
              old.getDurationMinutes(),
              blocks,
              dayStartMinute,
              dayEndMinute,
              null));
      return;
    }
    viewModel.setState(
        new CalenderState(
            e.getId(),
            e.getTitle(),
            e.getDescription(),
            formatWeekday(e.getWeekday()),
            formatTime(e.getTime()),
            formatMinutes(e.getDurationMinutes()),
            e.getDurationMinutes(),
            blocks,
            dayStartMinute,
            dayEndMinute,
            null));
  }

  /** Shows the error message, keeping what was already on the screen. */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setState(viewModel.getState().withError(errorMessage));
  }

  /** Turns a day into text for the screen, e.g. "Monday". */
  static String formatWeekday(DayOfWeek weekday) {
    return weekday.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
  }

  /** Turns a time into text for the screen, e.g. "14:30". */
  static String formatTime(LocalTime time) {
    return String.format("%02d:%02d", time.getHour(), time.getMinute());
  }

  /** Turns a number of minutes into text for the screen, e.g. 90 into "1 h 30 min". */
  static String formatMinutes(int minutes) {
    int hours = minutes / 60;
    int rest = minutes % 60;
    if (hours == 0) {
      return rest + " min";
    }
    if (rest == 0) {
      return hours + " h";
    }
    return hours + " h " + rest + " min";
  }
}
