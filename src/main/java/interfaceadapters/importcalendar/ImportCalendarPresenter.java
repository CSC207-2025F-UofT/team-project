package interfaceadapters.importcalendar;

import interfaceadapters.ViewModel;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import usecase.importcalendar.EventData;
import usecase.importcalendar.ImportCalendarOutputBoundary;
import usecase.importcalendar.ImportCalendarOutputData;

/**
 * Turns the calendar import use case's results into text the screen can show, and puts it in the
 * view model.
 */
public class ImportCalendarPresenter implements ImportCalendarOutputBoundary {
  private static final DateTimeFormatter DATE_TIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
  private final ViewModel<ImportCalendarState> viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the view model of the import screen
   */
  public ImportCalendarPresenter(ViewModel<ImportCalendarState> viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(ImportCalendarOutputData outputData) {
    List<EventRow> eventRows = new ArrayList<>();
    for (EventData event : outputData.getEvents()) {
      String formattedStartTime = event.getStart().format(DATE_TIME_FORMATTER);
      String formattedEndTime = event.getEnd().format(DATE_TIME_FORMATTER);
      long duration = Duration.between(event.getStart(), event.getEnd()).toMinutes();
      String formattedDuration = formatDuration(duration);
      eventRows.add(
          new EventRow(
              event.getId(),
              event.getTitle(),
              event.getDescription(),
              formattedStartTime,
              formattedEndTime,
              formattedDuration));
    }
    viewModel.setState(new ImportCalendarState(eventRows, outputData.getStatusMessage(), null));
  }

  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setState(viewModel.getState().withError(errorMessage));
  }

  /** Turns a number of minutes into text for the screen, e.g. 90 into "1 h 30 min". */
  static String formatDuration(long minutes) {
    long hours = minutes / 60;
    long remainingMinutes = minutes % 60;
    if (hours == 0) {
      return remainingMinutes + " min";
    }
    if (remainingMinutes == 0) {
      return hours + " h";
    }
    return hours + " h " + remainingMinutes + " min";
  }
}
