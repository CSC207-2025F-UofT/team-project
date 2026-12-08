package usecase.managetasks;

import java.util.List;

/** The result of a to-do list action: every task, plus the total estimated time. */
public class ManageTasksOutputData {

  private final List<TaskData> tasks;
  private final int totalMinutes; // sum of every Task's estimate

  /**
   * Creates the output data. The list is copied, so later changes to it have no effect.
   *
   * @param tasks the tasks to show
   * @param totalMinutes sum of every task's estimate
   */
  public ManageTasksOutputData(List<TaskData> tasks, int totalMinutes) {
    this.tasks = List.copyOf(tasks);
    this.totalMinutes = totalMinutes;
  }

  // getters
  public List<TaskData> getTasks() {
    return tasks;
  }

  public int getTotalMinutes() {
    return totalMinutes;
  }
}
