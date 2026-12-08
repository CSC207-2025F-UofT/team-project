package interfaceadapters.managetasks;

import interfaceadapters.ViewModel;
import java.util.ArrayList;
import java.util.List;
import usecase.managetasks.ManageTasksOutputBoundary;
import usecase.managetasks.ManageTasksOutputData;
import usecase.managetasks.TaskData;

/**
 * Turns the to-do list use case's results into text the screen can show, and puts it in the view
 * model.
 */
public class TaskPresenter implements ManageTasksOutputBoundary {

  private final ViewModel<TaskListState> viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the view model of the to-do list screen
   */
  public TaskPresenter(ViewModel<TaskListState> viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(ManageTasksOutputData output) {
    List<TaskRow> rows = new ArrayList<>();
    for (TaskData t : output.getTasks()) {
      rows.add(
          new TaskRow(
              t.getId(),
              t.getTitle(),
              t.getDescription(),
              t.getEstimatedMinutes(),
              formatMinutes(t.getEstimatedMinutes()),
              t.getCompleted(),
              formatStatus(t.getCompleted())));
    }
    String total = "Total: " + formatMinutes(output.getTotalMinutes());
    viewModel.setState(new TaskListState(rows, total, null));
  }

  /** Shows the error message, keeping the rows that were already on the screen. */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setState(viewModel.getState().withError(errorMessage));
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
    return hours + " h" + rest + " min";
  }

  /** Turns the stored completed status into words for the screen, e.g. "YES" into "Done". */
  static String formatStatus(String completed) {
    if (completed.equals("YES")) {
      return "Done";
    }
    if (completed.equals("NO")) {
      return "Not done";
    }
    return "N/A"; // "NA"
  }
}
