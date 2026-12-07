package usecase.managetasks;

/** The details of a task as typed by the student, passed from the controller to the interactor. */
public class ManageTasksInputData {
  private final String taskId;
  private final String title;
  private final String description;
  private final int estimatedMinutes;
  private final String completed;

  /**
   * Creates the input data.
   *
   * @param taskId id of the task being edited, or null when adding a new task
   * @param title the task's title
   * @param description optional details; may be ""
   * @param estimatedMinutes how long the task should take
   * @param completed "YES", "NO" or "NA"
   */
  public ManageTasksInputData(
      String taskId, String title, String description, int estimatedMinutes, String completed) {
    this.taskId = taskId; // null when adding a new Task
    this.title = title;
    this.description = description; // can be "" if user didn't input any description
    this.estimatedMinutes = estimatedMinutes;
    this.completed = completed;
  }

  // getters
  public String getTaskId() {
    return taskId;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public int getEstimatedMinutes() {
    return estimatedMinutes;
  }

  public String getCompleted() {
    return completed;
  }
}
