package interfaceadapters.scheduler;

import interfaceadapters.ViewModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import usecase.scheduler.SchedulerBlockData;
import usecase.scheduler.SchedulerOutputBoundary;
import usecase.scheduler.SchedulerOutputData;

/**
 * Turns the schedule generator's results into text the screen can show, and puts it in the view
 * model.
 */
public class SchedulerPresenter implements SchedulerOutputBoundary {

  private static final DateTimeFormatter DAY =
      DateTimeFormatter.ofPattern("EEE MMM d", Locale.ENGLISH);
  private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

  private final ViewModel<SchedulerState> viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the view model of the scheduler screen
   */
  public SchedulerPresenter(ViewModel<SchedulerState> viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(SchedulerOutputData output) {
    List<String> rows = new ArrayList<>();
    for (SchedulerBlockData b : output.getBlocks()) {
      // only list generated focus blocks; imported events are shown on the calendar
      if (!b.isFixed()) {
        rows.add(formatBlock(b));
      }
    }
    viewModel.setState(
        new SchedulerState(
            rows, output.getUnscheduledTaskTitles(), output.getStatusMessage(), null));
  }

  /** Shows the error message, keeping what was already on the screen. */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setState(viewModel.getState().withError(errorMessage));
  }

  /** Turns one block into a line of text for the screen: its day, start and end time, and title. */
  static String formatBlock(SchedulerBlockData b) {
    return b.getStart().format(DAY)
        + "  "
        + b.getStart().format(TIME)
        + "-"
        + b.getEnd().format(TIME)
        + "  "
        + b.getTitle();
  }
}
