package interfaceadapters.managetasks;

import usecase.managetasks.ManageTasksInputBoundary;
import usecase.managetasks.ManageTasksInputData;

/**
 * Turns the to-do list screen's button clicks into calls to the use case.
 *
 * <p>It packages the typed values into ManageTasksInputData and passes them to the interactor
 * through ManageTasksInputBoundary.
 */
public class TaskController {
  private static final String DEFAULT_STATUS = "NO";

  private final ManageTasksInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the use case to call
   */
  public TaskController(ManageTasksInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Adds a new task. New tasks start as "NO" (not completed).
   *
   * @param title the task's title
   * @param estimatedMinutes how long the task should take
   * @param description optional details
   */
  public void addTask(String title, int estimatedMinutes, String description) {
    interactor.addTask(
        new ManageTasksInputData(null, title, description, estimatedMinutes, DEFAULT_STATUS));
  }

  /**
   * Replaces a task's details.
   *
   * @param taskId id of the task to edit
   * @param title the new title
   * @param description the new details
   * @param estimatedMinutes the new estimate in minutes
   * @param completed "YES", "NO" or "NA"
   */
  public void editTask(
      String taskId, String title, String description, int estimatedMinutes, String completed) {
    interactor.editTask(
        new ManageTasksInputData(taskId, title, description, estimatedMinutes, completed));
  }

  /**
   * Deletes a task.
   *
   * @param taskId id of the task to delete
   */
  public void deleteTask(String taskId) {
    interactor.deleteTask(taskId);
  }

  /** Shows the saved tasks, for example when the app starts. */
  public void loadTasks() {
    interactor.loadTasks();
  }
}
