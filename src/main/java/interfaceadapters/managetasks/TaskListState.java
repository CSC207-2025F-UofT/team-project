package interfaceadapters.managetasks;

import java.util.List;

/**
 * What the to-do list screen shows: the rows, the total time, and an error message if the last
 * action failed.
 */
public class TaskListState {

  private final List<TaskRow> rows;
  private final String totalLabel;
  private final String error;

  /**
   * Creates the state. The list is copied, so later changes to it have no effect.
   *
   * @param rows the tasks to show
   * @param totalLabel the total time, ready to display, e.g. "Total: 1 h 30 min"
   * @param error the error to show, or null if the last action worked
   */
  public TaskListState(List<TaskRow> rows, String totalLabel, String error) {
    this.rows = List.copyOf(rows);
    this.totalLabel = totalLabel; // total time+
    this.error = error; // null if last action worked
  }

  /**
   * Returns what the screen shows before the student has done anything.
   *
   * @return a state with no tasks and no error
   */
  public static TaskListState empty() {
    return new TaskListState(List.of(), "Total: 0 min", null);
  }

  /**
   * Returns a copy of this state with an error message added.
   *
   * @param message the error to show
   * @return the new state; this one is not changed
   */
  public TaskListState withError(String message) {
    return new TaskListState(rows, totalLabel, message);
  }

  // getters
  public List<TaskRow> getRows() {
    return rows;
  }

  public String getTotalLabel() {
    return totalLabel;
  }

  /**
   * Returns the error message to show.
   *
   * @return the message, or null if there is no error to show
   */
  public String getError() {
    return error;
  }
}
