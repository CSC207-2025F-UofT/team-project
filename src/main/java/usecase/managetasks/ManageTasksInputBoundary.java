package usecase.managetasks;

/**
 * What the to-do list (use case 1) can do. The controller calls these methods; the interactor
 * implements them.
 */
public interface ManageTasksInputBoundary {
  /**
   * Adds a new task to the list.
   *
   * @param input the new task's details; its task id is ignored
   */
  void addTask(ManageTasksInputData input);

  /**
   * Replaces an existing task with new details.
   *
   * @param input the task's id and its new details
   */
  void editTask(ManageTasksInputData input);

  /**
   * Deletes a task.
   *
   * @param id the id of the task to delete
   */
  void deleteTask(String id);

  /** Shows the current list of tasks, for example when the app starts. */
  void loadTasks();
}
